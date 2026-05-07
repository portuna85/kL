package com.kraft.lotto.domain.winning;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WinningNumberRepository extends JpaRepository<WinningNumber, Integer> {
    Optional<WinningNumber> findTopByOrderByRoundNoDesc();
}
