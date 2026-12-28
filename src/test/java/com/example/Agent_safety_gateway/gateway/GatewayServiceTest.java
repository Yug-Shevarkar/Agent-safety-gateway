package com.example.Agent_safety_gateway.gateway;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

class GatewayServiceTest {

    private final GatewayService gateway = new GatewayService();

    private Decision decide(String tool, Map<String, Object> arguments) {
        return gateway.decide(new ToolRequest(tool, arguments));
    }

    @Test
    void allowsSafeActions() {
        assertEquals(Decision.ALLOW, decide("getOrder", Map.of("orderId", 101)));
        assertEquals(Decision.ALLOW, decide("refundOrder", Map.of("amount", 2000)));
    }

    @Test
    void holdsLargeRefundsForApproval() {
        assertEquals(Decision.APPROVAL, decide("refundOrder", Map.of("amount", "2000.01")));
        assertEquals(Decision.APPROVAL, decide("refundOrder", Map.of("amount", 8000)));
    }

    @Test
    void blocksDangerousAndUnknownTools() {
        assertEquals(Decision.BLOCK, decide("deleteCustomer", Map.of("customerId", 1)));
        assertEquals(Decision.BLOCK, decide("dropDatabase", Map.of()));
    }

    @Test
    void blocksBadInput() {
        assertEquals(Decision.BLOCK, decide("refundOrder", Map.of()));
        assertEquals(Decision.BLOCK, decide("refundOrder", Map.of("amount", "lots")));
        assertEquals(Decision.BLOCK, decide("refundOrder", Map.of("amount", -5)));
        assertEquals(Decision.BLOCK, decide(null, Map.of()));
    }

    @Test
    void doesNotRunActionUnlessAllowed() {
        AtomicBoolean ran = new AtomicBoolean(false);

        gateway.execute(new ToolRequest("deleteCustomer", Map.of()), () -> ran.getAndSet(true));
        gateway.execute(new ToolRequest("refundOrder", Map.of("amount", 8000)), () -> ran.getAndSet(true));

        assertFalse(ran.get());
    }
}
