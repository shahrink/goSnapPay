package com.gosnappay.card;

import com.gosnappay.card.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {
    List<Card> findByUsername(String username);
    Optional<Card> findByCardToken(String token);
}
