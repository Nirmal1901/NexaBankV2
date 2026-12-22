package com.nexabank.portal.service;

import com.nexabank.portal.model.Card;
import com.nexabank.portal.repository.CardRepository;
import java.util.List;

public class CardService {
    private final CardRepository cardRepository;
    private final AuditService auditService;

    public CardService(CardRepository cardRepository, AuditService auditService) {
        this.cardRepository = cardRepository;
        this.auditService = auditService;
    }

    public List<Card> listCards(String owner) throws Exception {
        return cardRepository.findByOwner(owner);
    }

    public boolean freezeCard(String cardId, String owner) throws Exception {
        boolean changed = cardRepository.setStatus(cardId, owner, "FROZEN");
        if (changed) {
            auditService.recordAndNotify(owner, "CARD_FREEZE", cardId);
        }
        return changed;
    }

    public boolean unfreezeCard(String cardId, String owner) throws Exception {
        boolean changed = cardRepository.setStatus(cardId, owner, "ACTIVE");
        if (changed) {
            auditService.recordAndNotify(owner, "CARD_UNFREEZE", cardId);
        }
        return changed;
    }
}
