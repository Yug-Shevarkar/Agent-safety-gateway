package com.example.Agent_safety_gateway.approval;

import com.example.Agent_safety_gateway.audit.AuditRepository;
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
    private final AuditRepository audit;

    public ApprovalService(ApprovalRepository approvals, ShopService shop, OrderRepository orders,
            AuditRepository audit) {
        this.audit = audit;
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
        try {
            Refund refund = shop.createRefund(
                    new RefundRequest(approval.orderId(), approval.amount(), approval.reason()));
            audit.record(manager, "refundOrder", describe(approval), "APPROVED", id,
                    refund == null ? "Done" : "Refund #" + refund.getId());
            return refund;
        } catch (RuntimeException e) {
            audit.recordFailure(manager, "refundOrder", describe(approval), id);
            throw e;
        }
    }

    @Transactional
    public void reject(Long id, String manager) {
        claim(id, "REJECTED", manager);
        audit.record(manager, "refundOrder", describe(approvals.findById(id)), "REJECTED", id, "Not run");
    }

    private String describe(Approval approval) {
        return "orderId=" + approval.orderId() + ", amount=" + approval.amount()
                + ", reason=" + approval.reason();
    }

    private void claim(Long id, String status, String manager) {
        if (!approvals.decide(id, status, manager)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Approval not found, expired or already decided");
        }
    }
}
