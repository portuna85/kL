package com.kraft.lotto.service.purchase;

import com.kraft.core.common.SixNumberSet;
import com.kraft.core.common.crypto.AesGcmCipher;
import com.kraft.core.common.crypto.Sha256Hasher;
import com.kraft.core.common.error.DuplicateResourceException;
import com.kraft.lotto.domain.purchase.PurchaseTicket;
import com.kraft.lotto.domain.purchase.PurchaseTicketRepository;
import com.kraft.lotto.domain.purchase.PurchaseTicketRow;
import com.kraft.lotto.domain.purchase.PurchaseTicketSource;
import com.kraft.lotto.service.qr.ParsedQrTicket;
import com.kraft.lotto.service.qr.QrPayloadParser;
import com.kraft.lotto.web.api.purchase.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class PurchaseTicketService {

    private static final int CURRENT_KEY_ID = 1;

    private final PurchaseTicketRepository ticketRepository;
    private final QrPayloadParser qrPayloadParser;
    private final AesGcmCipher cipher;
    private final Sha256Hasher hasher;

    public PurchaseTicketService(PurchaseTicketRepository ticketRepository,
                                 QrPayloadParser qrPayloadParser,
                                 AesGcmCipher cipher,
                                 Sha256Hasher hasher) {
        this.ticketRepository = ticketRepository;
        this.qrPayloadParser = qrPayloadParser;
        this.cipher = cipher;
        this.hasher = hasher;
    }

    @Transactional
    public PurchaseTicketResponse createFromQr(Long memberId, CreatePurchaseTicketQrRequest request) {
        ParsedQrTicket parsed = qrPayloadParser.parse(request.rawPayload());
        String hash = hasher.hash(request.rawPayload());
        if (ticketRepository.existsByRawQrHash(hash)) {
            throw new DuplicateResourceException("이미 등록된 QR 티켓입니다.");
        }
        byte[] cipherText = cipher.encrypt(request.rawPayload());

        PurchaseTicket ticket = new PurchaseTicket(
                memberId, parsed.roundNo(), hash, cipherText,
                CURRENT_KEY_ID, PurchaseTicketSource.QR_SCAN, Instant.now()
        );
        for (var row : parsed.rows()) {
            ticket.addRow(new PurchaseTicketRow(row.rowLabel(), row.numbers()));
        }
        try {
            PurchaseTicket saved = ticketRepository.save(ticket);
            return toResponse(saved);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateResourceException("이미 등록된 QR 티켓입니다.");
        }
    }

    @Transactional
    public PurchaseTicketResponse createManual(Long memberId, CreatePurchaseTicketManualRequest request) {
        // 수동 입력의 경우 raw_qr_hash는 없으므로 가상의 unique 값 생성 (member+round+uuid)
        String pseudo = "manual:" + memberId + ":" + request.roundNo() + ":" + UUID.randomUUID();
        String hash = hasher.hash(pseudo);

        PurchaseTicket ticket = new PurchaseTicket(
                memberId, request.roundNo(), hash, null,
                CURRENT_KEY_ID, PurchaseTicketSource.MANUAL, Instant.now()
        );
        for (var row : request.rows()) {
            // 정규화 검증 (1~45, 6개, 중복없음)
            List<Integer> normalized = SixNumberSet.from(row.numbers()).numbers();
            ticket.addRow(new PurchaseTicketRow(row.label(), normalized));
        }
        return toResponse(ticketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public PurchaseTicketPageResponse list(Long memberId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page/size가 올바르지 않습니다.");
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "scannedAt"));
        Page<PurchaseTicket> p = ticketRepository.findByMemberId(memberId, pageable);
        List<PurchaseTicketResponse> content = p.getContent().stream().map(this::toResponse).toList();
        return new PurchaseTicketPageResponse(content, p.getNumber(), p.getSize(),
                p.getTotalElements(), p.getTotalPages(), p.hasNext());
    }

    @Transactional(readOnly = true)
    public PurchaseTicketResponse get(Long memberId, Long ticketId) {
        return toResponse(ticketRepository.findByIdAndMemberId(ticketId, memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "티켓을 찾을 수 없습니다.")));
    }

    @Transactional
    public void delete(Long memberId, Long ticketId) {
        PurchaseTicket t = ticketRepository.findByIdAndMemberId(ticketId, memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "티켓을 찾을 수 없습니다."));
        ticketRepository.delete(t);
    }

    private PurchaseTicketResponse toResponse(PurchaseTicket t) {
        List<PurchaseTicketRowResponse> rows = t.getRows().stream()
                .map(r -> new PurchaseTicketRowResponse(r.getId(), r.getRowLabel(), r.getNumbers()))
                .toList();
        return new PurchaseTicketResponse(t.getId(), t.getRoundNo(), t.getSource(), t.getScannedAt(), rows);
    }
}
