package com.gosnappay.queue;

import com.gosnappay.billing.BillingService;
import com.gosnappay.billing.model.Subscription;
import com.gosnappay.payment.PaymentService;
import com.gosnappay.payment.dto.PaymentRequest;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class BillingQueueConsumer {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private BillingService service;

    @RabbitListener(queues = "billingQueue")
    public void processBilling(Subscription subscription) {
        boolean paymentSuccess = mockPayment(subscription);

        if (paymentSuccess) {
            subscription.setNextBillingDate(subscription.getNextBillingDate().plusMonths(1));
        } else {
            service.requeue(subscription);
        }

        service.save(subscription);
    }

    private boolean mockPayment(Subscription sub) {
        boolean flag = new Random().nextBoolean();
        if(flag) {
            paymentService.charge(new PaymentRequest(sub.getCardToken(), sub.getAmount(), sub.getMerchantName(), "charging from queue"));
        }
        return flag;
    }
}

