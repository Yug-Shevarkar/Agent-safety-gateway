package com.example.Agent_safety_gateway.approval;

import com.example.Agent_safety_gateway.shop.OrderRepository;
import com.example.Agent_safety_gateway.shop.Refund;
import com.example.Agent_safety_gateway.shop.RefundRequest;
import com.example.Agent_safety_gateway.shop.ShopService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ApprovalService {

    private final ApprovalRepository approvals;
    private final ShopService shop;
    private final OrderRepository orders;

    public ApprovalService(ApprovalRepository approvals, ShopService shop, OrderRepository orders) {
        this.approvals = approvals;
        this.shop = shop;
        this.orders = orders;
    }

    public List<Approval> pending() {
        return approvals.findPending();
    }

    // One transaction: if the refund fails, the approval goes back to PENDING
    @Transactional
    public Refund approve(Long id, String manager) {
        claim(id, "APPROVED", manager);
        Approval approval = approvals.findById(id);
        orders.findById(approval.orderId())
                .ifPresent(order -> orders.lockCustomer(order.getCustomerId()));
        return shop.createRefund(
                new RefundRequest(approval.orderId(), approval.amount(), approval.reason()));
    }

    @Transactional
    public void reject(Long id, String manager) {
        claim(id, "REJECTED", manager);
    }

    private void claim(Long id, String status, String manager) {
        if (!approvals.decide(id, status, manager)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Approval not found, expired or already decided");
        }
    }
}
