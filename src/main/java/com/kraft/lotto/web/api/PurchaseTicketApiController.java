package com.kraft.lotto.web.api;

import com.kraft.core.web.auth.CurrentMemberId;
import com.kraft.lotto.service.purchase.PurchaseTicketService;
import com.kraft.lotto.web.api.purchase.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lotto/tickets")
public class PurchaseTicketApiController {

    private final PurchaseTicketService service;

    public PurchaseTicketApiController(PurchaseTicketService service) {
        this.service = service;
    }

    @PostMapping("/qr")
    public ResponseEntity<PurchaseTicketResponse> createFromQr(
            @CurrentMemberId Long memberId,
            @Valid @RequestBody CreatePurchaseTicketQrRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createFromQr(memberId, request));
    }

    @PostMapping("/manual")
    public ResponseEntity<PurchaseTicketResponse> createManual(
            @CurrentMemberId Long memberId,
            @Valid @RequestBody CreatePurchaseTicketManualRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createManual(memberId, request));
    }

    @GetMapping
    public PurchaseTicketPageResponse list(
            @CurrentMemberId Long memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return service.list(memberId, page, size);
    }

    @GetMapping("/{id}")
    public PurchaseTicketResponse get(@CurrentMemberId Long memberId, @PathVariable Long id) {
        return service.get(memberId, id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@CurrentMemberId Long memberId, @PathVariable Long id) {
        service.delete(memberId, id);
        return ResponseEntity.noContent().build();
    }
}
