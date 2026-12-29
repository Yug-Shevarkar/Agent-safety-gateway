package com.example.Agent_safety_gateway.web;

import com.example.Agent_safety_gateway.approval.ApprovalService;
import com.example.Agent_safety_gateway.audit.AuditRepository;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DashboardController {

    private final ApprovalService approvals;
    private final AuditRepository audit;

    public DashboardController(ApprovalService approvals, AuditRepository audit) {
        this.approvals = approvals;
        this.audit = audit;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("pending", approvals.pending());
        model.addAttribute("history", audit.recent());
        return "dashboard";
    }

    @PostMapping("/dashboard/approvals/{id}/approve")
    public String approve(@PathVariable("id") Long id, Principal manager, RedirectAttributes redirect) {
        try {
            approvals.approve(id, manager.getName());
            redirect.addFlashAttribute("message", "Approval #" + id + " approved");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("message", e.getReason());
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/dashboard/approvals/{id}/reject")
    public String reject(@PathVariable("id") Long id, Principal manager, RedirectAttributes redirect) {
        try {
            approvals.reject(id, manager.getName());
            redirect.addFlashAttribute("message", "Approval #" + id + " rejected");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("message", e.getReason());
        }
        return "redirect:/dashboard";
    }
}
