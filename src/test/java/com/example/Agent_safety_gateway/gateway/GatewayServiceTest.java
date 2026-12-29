package com.example.Agent_safety_gateway.gateway;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.example.Agent_safety_gateway.approval.ApprovalRepository;
import com.example.Agent_safety_gateway.audit.AuditRepository;
import com.example.Agent_safety_gateway.limits.CallLimiter;
import com.example.Agent_safety_gateway.shop.CustomerOrder;
import com.example.Agent_safety_gateway.shop.OrderRepository;
import com.example.Agent_safety_gateway.shop.RefundRepository;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GatewayServiceTest {

    private final PolicyRepository policies = mock(PolicyRepository.class);
    private final OrderRepository orders = mock(OrderRepository.class);
    private final RefundRepository refunds = mock(RefundRepository.class);
    private final ApprovalRepository approvals = mock(ApprovalRepository.class);
    private final CallLimiter limiter = mock(CallLimiter.class);
    private final AuditRepository audit = mock(AuditRepository.class);
    private final GatewayService gateway =
            new GatewayService(policies, orders, refunds, approvals, limiter, audit);

    @BeforeEach
    void setUp() {
        CustomerOrder order = mock(CustomerOrder.class);
        when(order.getCustomerId()).thenReturn(1L);
        when(orders.findById(102L)).thenReturn(Optional.of(order));
        when(policies.limit("auto_refund_limit")).thenReturn(new BigDecimal("2000"));
        when(policies.limit("daily_refund_limit")).thenReturn(new BigDecimal("2000"));
        when(policies.isBlocked("deleteCustomer")).thenReturn(true);
        refundedToday("0");
        when(limiter.allow(any(), any())).thenReturn(true);
    }

    private void refundedToday(String amount) {
        when(refunds.totalForCustomerSince(eq(1L), any())).thenReturn(new BigDecimal(amount));
    }

    private ToolRequest refund(Object amount) {
        return new ToolRequest("refundOrder", Map.of("orderId", 102, "amount", amount));
    }

    @Test
    void allowsSafeActions() {
        assertEquals(Decision.ALLOW, gateway.decide(new ToolRequest("getOrder", Map.of("orderId", 102))));
        assertEquals(Decision.ALLOW, gateway.decide(refund(2000)));
    }

    @Test
    void holdsLargeRefunds() {
        assertEquals(Decision.APPROVAL, gateway.decide(refund(8000)));
    }

    @Test
    void holdsSplitRefunds() {
        refundedToday("1500");

        assertEquals(Decision.ALLOW, gateway.decide(refund(500)));
        assertEquals(Decision.APPROVAL, gateway.decide(refund(501)));
    }

    @Test
    void changingALimitChangesTheDecision() {
        assertEquals(Decision.APPROVAL, gateway.decide(refund(3000)));

        when(policies.limit("auto_refund_limit")).thenReturn(new BigDecimal("5000"));
        when(policies.limit("daily_refund_limit")).thenReturn(new BigDecimal("5000"));

        assertEquals(Decision.ALLOW, gateway.decide(refund(3000)));
    }

    @Test
    void blocksBlockedUnknownAndBadRequests() {
        assertEquals(Decision.BLOCK, gateway.decide(new ToolRequest("deleteCustomer", Map.of())));
        assertEquals(Decision.BLOCK, gateway.decide(new ToolRequest("dropDatabase", Map.of())));
        assertEquals(Decision.BLOCK, gateway.decide(refund(-5)));
        assertEquals(Decision.BLOCK, gateway.decide(refund("lots")));
        assertEquals(Decision.BLOCK, gateway.decide(new ToolRequest("refundOrder", Map.of("amount", 100))));
    }

    @Test
    void savesHeldRefunds() {
        gateway.execute(refund(8000), () -> null);

        verify(approvals).create(102L, new BigDecimal("8000"), "No reason given");
    }

    @Test
    void stopsWhenOverTheLimit() {
        when(limiter.allow(any(), any())).thenReturn(false);
        AtomicBoolean ran = new AtomicBoolean(false);

        GatewayResult<Boolean> result = gateway.execute(refund(100), () -> ran.getAndSet(true));

        assertEquals(Decision.STOP, result.decision());
        assertFalse(ran.get());
    }

    @Test
    void logsBlockedCalls() {
        gateway.execute(new ToolRequest("deleteCustomer", Map.of()), () -> null);

        verify(audit).record("anonymous", "deleteCustomer", "customer=null {}", "BLOCK", null, "Not run");
    }

    @Test
    void blocksAnotherCustomersOrder() {
        Map<String, Object> order = Map.of("orderId", 102);

        assertEquals(Decision.ALLOW, gateway.decide(new ToolRequest("getOrder", order, 1L)));
        assertEquals(Decision.BLOCK, gateway.decide(new ToolRequest("getOrder", order, 2L)));
    }

    @Test
    void doesNotRunActionUnlessAllowed() {
        AtomicBoolean ran = new AtomicBoolean(false);

        gateway.execute(refund(8000), () -> ran.getAndSet(true));

        assertFalse(ran.get());
    }
}
