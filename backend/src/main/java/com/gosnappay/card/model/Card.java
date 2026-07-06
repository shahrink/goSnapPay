package com.gosnappay.card.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "gosnappay_card")
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false)
    public String username;
    @Column(name = "card_token", nullable = false)
    private String cardToken;
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}