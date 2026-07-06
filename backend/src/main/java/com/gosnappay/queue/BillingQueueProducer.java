package com.gosnappay.queue;

import com.gosnappay.billing.model.Subscription;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BillingQueueProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendBillingMessage(Subscription subscription) {
        rabbitTemplate.convertAndSend("billingExchange", "billing.key", subscription);
    }
}

