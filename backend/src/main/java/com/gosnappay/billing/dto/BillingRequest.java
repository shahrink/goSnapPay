package com.gosnappay.billing.dto;

import com.gosnappay.billing.model.SubscriptionType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BillingRequest {
    public String username;
    private String cardToken;
    private Double amount;
    private String merchantName;
    private SubscriptionType subscriptionType;
}
