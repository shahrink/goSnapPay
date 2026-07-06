package com.gosnappay.payment.controller;

import com.gosnappay.payment.PaymentService;
import com.gosnappay.payment.dto.PaymentRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/charge")
    public ResponseEntity<?> charge(@RequestBody PaymentRequest paymentRequest) {
        try {
            return ResponseEntity.ok(paymentService.charge(paymentRequest));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("");
        }
    }

    @PostMapping("/pay")
    public ResponseEntity<?> pay(@RequestHeader("Authorization") String token,
                                 @RequestBody PaymentRequest paymentRequest) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            return ResponseEntity.ok(paymentService.pay(token, paymentRequest));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Payment failed");
        }
    }
}
