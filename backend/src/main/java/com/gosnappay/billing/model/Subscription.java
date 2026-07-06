package com.gosnappay.billing.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "gosnappay_billing")
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    public String username;
    @Column(name = "card_token", nullable = false)
    private String cardToken;
    private Double amount;
    @Column(name = "merchant_name", nullable = false)
    private String merchantName;
    private LocalDate nextBillingDate;
    private SubscriptionType subscriptionType;
    private boolean active;
}
