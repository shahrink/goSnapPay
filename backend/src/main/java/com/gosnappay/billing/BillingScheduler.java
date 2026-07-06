package com.gosnappay.billing;

import com.gosnappay.billing.model.Subscription;
import com.gosnappay.queue.BillingQueueProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BillingScheduler {

    @Autowired
    private BillingService service;

    @Autowired
    private BillingQueueProducer producer;

    @Scheduled(cron = "0 0 0 * * ?") // every midnight
    public void enqueueDueBillings() {
        List<Subscription> dueList = service.getDueSubscriptions();
        dueList.forEach(producer::sendBillingMessage);
    }
}

