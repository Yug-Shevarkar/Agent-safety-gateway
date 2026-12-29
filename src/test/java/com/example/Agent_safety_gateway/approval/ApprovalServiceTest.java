package com.example.Agent_safety_gateway.approval;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.Agent_safety_gateway.audit.AuditRepository;
import com.example.Agent_safety_gateway.shop.OrderRepository;
import com.example.Agent_safety_gateway.shop.ShopService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ApprovalServiceTest {

    private final ApprovalRepository approvals = mock(ApprovalRepository.class);
    private final ShopService shop = mock(ShopService.class);
    private final ApprovalService service =
            new ApprovalService(approvals, shop, mock(OrderRepository.class),
                    mock(AuditRepository.class));

    @Test
    void approvingTwiceRefundsOnce() {
        when(approvals.decide(1L, "APPROVED", "manager")).thenReturn(true, false);
        when(approvals.findById(1L))
                .thenReturn(new Approval(1L, 102L, new BigDecimal("8000"), "Broken"));

        service.approve(1L, "manager");

        assertThrows(ResponseStatusException.class, () -> service.approve(1L, "manager"));
        verify(shop, times(1)).createRefund(any());
    }
}
