package com.flight.bookings.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Pushes a message to WebSocket subscribers so open browsers refresh their deal lists.
 * Runs only after the transaction commits, so clients never re-fetch stale data.
 */
@Component
@RequiredArgsConstructor
public class DealUpdatesNotifier {

    public static final String DEALS_TOPIC = "/topic/deals";

    private final SimpMessagingTemplate messagingTemplate;

    @TransactionalEventListener
    public void onDealsChanged(DealsChangedEvent event) {
        messagingTemplate.convertAndSend(DEALS_TOPIC, "UPDATE");
    }
}
