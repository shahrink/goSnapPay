package com.gosnappay.billing.controller;

import com.gosnappay.billing.BillingService;
import com.gosnappay.billing.dto.BillingRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/billing")
public class BillingController {

    @Autowired
    private BillingService billingService;

    @PostMapping("/subscribe")
    public ResponseEntity<?> subscribe(@RequestBody BillingRequest billingRequest) {
        try {
            return ResponseEntity.ok(billingService.subscribe(billingRequest));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Subscription Failed");
        }
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<?> cancelSubscription(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(billingService.unsubscribe(id));
        } catch (Exception e) {
            return ResponseEntity.ok("Subscription cancelled");
        }
    }

    @PutMapping("/reactivate/{id}")
    public ResponseEntity<?> reactivateSubscription(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(billingService.reactivateSubscription(id));
        } catch (Exception e) {
            return ResponseEntity.ok("Subscription reactivated");
        }
    }
}
