package com.gosnappay.billing;

import com.gosnappay.billing.dto.BillingRequest;
import com.gosnappay.billing.model.Subscription;
import com.gosnappay.billing.model.SubscriptionType;
import com.gosnappay.card.model.Card;
import com.gosnappay.payment.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class BillingService {

    private final PaymentService paymentService;
    private final BillingRepository billingRepository;

    @Autowired
    public BillingService(PaymentService paymentService, BillingRepository billingRepository) {
        this.paymentService = paymentService;
        this.billingRepository = billingRepository;
    }

    public Subscription subscribe(BillingRequest billingRequest) {
        Card card = paymentService.getCardByToken(billingRequest.getCardToken());

        Subscription subscription = new Subscription();
        subscription.setCardToken(billingRequest.getCardToken());
        subscription.setAmount(billingRequest.getAmount());
        subscription.setMerchantName(billingRequest.getMerchantName());
        subscription.setUsername(card.getUsername());
        subscription.setSubscriptionType(billingRequest.getSubscriptionType());
        subscription.setActive(true);
        subscription.setNextBillingDate(calculateNextBillingDate(billingRequest.getSubscriptionType()));

        return billingRepository.save(subscription);
    }

    public Subscription unsubscribe(Long subscriptionId) {
        Subscription subscription = billingRepository.findById(subscriptionId)
                .orElseThrow(() -> new NoSuchElementException("Subscription not found with id: " + subscriptionId));

        if (!subscription.isActive()) {
            throw new IllegalStateException("Subscription is already inactive.");
        }

        subscription.setActive(false);
        return billingRepository.save(subscription);
    }

    public Subscription reactivateSubscription(Long subscriptionId) {
        Subscription subscription = billingRepository.findById(subscriptionId)
                .orElseThrow(() -> new NoSuchElementException("Subscription not found with id: " + subscriptionId));

        if (subscription.isActive()) {
            throw new IllegalStateException("Subscription is already active.");
        }

        subscription.setActive(true);
        subscription.setNextBillingDate(calculateNextBillingDate(subscription.getSubscriptionType()));
        return billingRepository.save(subscription);
    }

    private LocalDate calculateNextBillingDate(SubscriptionType subscriptionType) {
        LocalDate today = LocalDate.now();

        return switch (subscriptionType) {
            case MONTHLY -> today.plusMonths(1);
            case YEARLY -> today.plusYears(1);
            case WEEKLY -> today.plusWeeks(1);
        };
    }

    public void save(Subscription sub) {
        billingRepository.save(sub);
    }

    public void requeue(Subscription sub) {
        billingRepository.save(sub); // save — picked up in next day's run
    }

    public List<Subscription> getDueSubscriptions() {
        return billingRepository.findByNextBillingDateAndActive(LocalDate.now(), true);
    }
}
