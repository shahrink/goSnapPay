package com.gosnappay.card;

import com.gosnappay.card.dto.CardRequest;
import com.gosnappay.card.model.Card;
import com.gosnappay.jwt.JWTService;
import com.gosnappay.utils.CardCryptoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CardService {

    @Autowired
    private final JWTService jwtService;

    @Autowired
    private final CardRepository cardRepository;

    @Value("${app.card.secretKey}")
    private String cardTokenSecretKey;

    public String tokenize(String jwtToken, CardRequest cardRequest) throws Exception {
        String username = jwtService.extractUsername(jwtToken);
        String payload = cardRequest.cardNumber + "|" + cardRequest.expiry + "|" + cardRequest.cvv;
        String cardToken = CardCryptoUtil.encrypt(payload, cardTokenSecretKey);
        if (cardRepository.findByCardToken(cardToken).isPresent()) {
            throw new IllegalArgumentException("Card is already exists");
        }
        Card newCard = new Card();
        newCard.setUsername(username);
        newCard.setCardToken(cardToken);
        cardRepository.save(newCard);
        return cardToken;
    }
}
