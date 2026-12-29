package com.example.Agent_safety_gateway.approval;

import com.example.Agent_safety_gateway.shop.Refund;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final ApprovalService service;

    public ApprovalController(ApprovalService service) {
        this.service = service;
    }

    @GetMapping
    public List<Approval> pending() {
        return service.pending();
    }

    @PostMapping("/{id}/approve")
    public Refund approve(@PathVariable("id") Long id, Principal manager) {
        return service.approve(id, manager.getName());
    }

    @PostMapping("/{id}/reject")
    public void reject(@PathVariable("id") Long id, Principal manager) {
        service.reject(id, manager.getName());
    }
}
