package com.gosnappay.payment.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "gosnappay_payment")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false)
    public String username;
    @Column(name = "card_token", nullable = false)
    private String cardToken;
    private Double amount;
    @Column(name = "merchant_name", nullable = false)
    private String merchantName;
    private String description;
}
