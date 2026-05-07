package com.kraft.lotto.service.winning;

import com.kraft.lotto.domain.winning.WinningNumber;
import com.kraft.lotto.domain.winning.WinningNumberRepository;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;

@Service
public class WinningNumberService {

    private static final Logger log = LoggerFactory.getLogger(WinningNumberService.class);

    private final WinningNumberRepository winningNumberRepository;
    private final WinningNumberFetcher winningNumberFetcher;
    private final ObjectProvider<MeterRegistry> meterRegistry;
    private final ApplicationEventPublisher eventPublisher;
    private final WinningFetchProperties properties;

    public WinningNumberService(
            WinningNumberRepository winningNumberRepository,
            WinningNumberFetcher winningNumberFetcher,
            ObjectProvider<MeterRegistry> meterRegistry,
            ApplicationEventPublisher eventPublisher,
            WinningFetchProperties properties
    ) {
        this.winningNumberRepository = winningNumberRepository;
        this.winningNumberFetcher = winningNumberFetcher;
        this.meterRegistry = meterRegistry;
        this.eventPublisher = eventPublisher;
        this.properties = properties;
    }

    @Transactional
    @Retryable(
            retryFor = WinningNumberFetchException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2.0)
    )
    public WinningNumber fetchAndSaveRound(int roundNo) {
        return winningNumberRepository.findById(roundNo).orElseGet(() -> {
            WinningNumberSnapshot snapshot = winningNumberFetcher.fetchByRound(roundNo);
            WinningNumber wn = new WinningNumber(
                    snapshot.roundNo(), snapshot.numbers(), snapshot.bonus(),
                    snapshot.drawnAt(), snapshot.fetchedAt()
            );
            MeterRegistry registry = meterRegistry.getIfAvailable();
            if (registry != null) {
                registry.counter("kraft.lotto.winning.fetch.success").increment();
            }
            WinningNumber saved = winningNumberRepository.save(wn);
            eventPublisher.publishEvent(new WinningNumberFetchedEvent(saved.getRoundNo()));
            return saved;
        });
    }

    @Transactional
    public WinningNumber fetchAndSaveRoundWithSkipMetric(int roundNo) {
        return winningNumberRepository.findById(roundNo)
                .map(existing -> {
                    log.info("Winning number already exists. skip round={}", roundNo);
                    MeterRegistry registry = meterRegistry.getIfAvailable();
                    if (registry != null) {
                        registry.counter("kraft.lotto.winning.fetch.skipped").increment();
                    }
                    return existing;
                })
                .orElseGet(() -> fetchAndSaveRound(roundNo));
    }

    @Transactional
    public WinningNumber fetchAndSaveLatestExpectedRound() {
        int expected = WinningRoundCalculator.expectedRound(Instant.now(), ZoneId.of(properties.zone()));
        return fetchAndSaveRoundWithSkipMetric(expected);
    }

    @Transactional(readOnly = true)
    public WinningNumber getByRound(int roundNo) {
        return winningNumberRepository.findById(roundNo)
                .orElseThrow(() -> new EntityNotFoundException("해당 회차 당첨번호가 없습니다."));
    }

    @Transactional(readOnly = true)
    public WinningNumber getLatest() {
        return winningNumberRepository.findTopByOrderByRoundNoDesc()
                .orElseThrow(() -> new EntityNotFoundException("저장된 당첨번호가 없습니다."));
    }

    @Scheduled(cron = "${kraft.lotto.winning.fetch.cron:0 0 22 * * SAT}",
               zone = "${kraft.lotto.winning.fetch.zone:Asia/Seoul}")
    public void scheduledFetch() {
        try {
            fetchAndSaveLatestExpectedRound();
        } catch (Exception e) {
            log.error("스케줄 당첨번호 수집 실패: {}", e.getMessage());
        }
    }

    @Recover
    public WinningNumber recover(WinningNumberFetchException ex, int roundNo) {
        MeterRegistry registry = meterRegistry.getIfAvailable();
        if (registry != null) {
            registry.counter("kraft.lotto.winning.fetch.failures").increment();
        }
        throw ex;
    }
}
