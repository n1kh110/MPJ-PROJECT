package com.securevote.mvp.controller;

import com.securevote.mvp.model.Role;
import com.securevote.mvp.model.User;
import com.securevote.mvp.repo.UserRepository;
import com.securevote.mvp.service.AuditService;
import com.securevote.mvp.service.ElectionService;
import com.securevote.mvp.service.VotingService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final UserRepository userRepository;
    private final ElectionService electionService;
    private final VotingService votingService;
    private final AuditService auditService;

    public HomeController(UserRepository userRepository, ElectionService electionService, VotingService votingService, AuditService auditService) {
        this.userRepository = userRepository;
        this.electionService = electionService;
        this.votingService = votingService;
        this.auditService = auditService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("elections", electionService.findAll());
        model.addAttribute("auditLogs", auditService.latest());
        model.addAttribute("recentVotes", votingService.recentVotes());
        model.addAttribute("totalUsers", userRepository.count());

        if (currentUser.getRole() == Role.ADMIN) {
            return "dashboard-admin";
        } else if (currentUser.getRole() == Role.AUDITOR) {
            return "dashboard-auditor";
        }
        return "dashboard-voter";
    }
}
