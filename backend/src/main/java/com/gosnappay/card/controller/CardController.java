package com.gosnappay.card.controller;

import com.gosnappay.card.CardService;
import com.gosnappay.card.dto.CardRequest;
import com.gosnappay.card.dto.CardTokenizeResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/card")
public class CardController {

    @Autowired
    private CardService goSnapPayCardService;

    @PostMapping("/tokenize")
    public ResponseEntity<?> tokenizeCard(@RequestHeader("Authorization") String token,
                                               @RequestBody CardRequest cardRequest) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            String cardToken = goSnapPayCardService.tokenize(token, cardRequest);
            return ResponseEntity.ok(new CardTokenizeResponse(cardToken));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Encryption error: " + e.getMessage());
        }
    }
}
