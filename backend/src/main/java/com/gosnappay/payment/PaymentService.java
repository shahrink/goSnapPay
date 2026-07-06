package com.gosnappay.payment;

import com.gosnappay.card.CardRepository;
import com.gosnappay.card.model.Card;
import com.gosnappay.jwt.JWTService;
import com.gosnappay.payment.dto.PaymentRequest;
import com.gosnappay.payment.model.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {

    @Autowired
    private final CardRepository cardRepository;
    @Autowired
    private final PaymentRepository paymentRepository;
    @Autowired
    private final JWTService jwtService;

    public Payment charge(PaymentRequest request) {
        Card card = getCardByToken(request.getCardToken());

        Payment payment = buildPaymentFromRequest(request, card.getUsername());
        return paymentRepository.save(payment);
    }

    public Payment pay(String jwtToken, PaymentRequest request) {
        String usernameFromToken = jwtService.extractUsername(jwtToken);
        Card card = getCardByToken(request.getCardToken());

        if (!card.getUsername().equals(usernameFromToken)) {
            throw new IllegalArgumentException("User does not match the card owner: " + usernameFromToken);
        }

        Payment payment = buildPaymentFromRequest(request, card.getUsername());
        return paymentRepository.save(payment);
    }

    public Card getCardByToken(String cardToken) {
        return cardRepository.findByCardToken(cardToken)
                .orElseThrow(() -> new IllegalArgumentException("Card not found with token: " + cardToken));
    }

    private Payment buildPaymentFromRequest(PaymentRequest request, String username) {
        Payment payment = new Payment();
        payment.setUsername(username);
        payment.setCardToken(request.getCardToken());
        payment.setAmount(request.getAmount());
        payment.setDescription(request.getDescription());
        payment.setMerchantName(request.getMerchantName());
        return payment;
    }
}
