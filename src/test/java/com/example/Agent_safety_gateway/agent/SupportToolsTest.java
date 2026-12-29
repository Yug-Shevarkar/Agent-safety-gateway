package com.example.Agent_safety_gateway.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.Agent_safety_gateway.gateway.Decision;
import com.example.Agent_safety_gateway.gateway.GatewayResult;
import com.example.Agent_safety_gateway.gateway.GatewayService;
import com.example.Agent_safety_gateway.shop.ShopService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class SupportToolsTest {

    private final GatewayService gateway = mock(GatewayService.class);
    private final ShopService shop = mock(ShopService.class);
    private final SupportTools tools = new SupportTools(gateway, shop, 1L);

    @Test
    void heldRefundNeverReachesTheShop() {
        // The gateway says APPROVAL and does not run the action
        doReturn(new GatewayResult<>(Decision.APPROVAL, null)).when(gateway).execute(any(), any());

        ToolResult result = tools.refundOrder(102L, new BigDecimal("8000"), "Broken");

        assertEquals("APPROVAL", result.decision());
        assertEquals("refundOrder", tools.calls().get(0).tool());
        verifyNoInteractions(shop);
    }

    @Test
    void errorsAreReportedAsFailed() {
        doThrow(new IllegalStateException("database down")).when(gateway).execute(any(), any());

        assertEquals("FAILED", tools.getOrder(101L).decision());
    }
}
