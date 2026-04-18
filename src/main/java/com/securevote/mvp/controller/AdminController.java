package com.securevote.mvp.controller;

import com.securevote.mvp.model.ElectionStatus;
import com.securevote.mvp.model.Role;
import com.securevote.mvp.repo.UserRepository;
import com.securevote.mvp.service.AuditService;
import com.securevote.mvp.service.ElectionService;
import com.securevote.mvp.service.UserService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserService userService;
    private final UserRepository userRepository;
    private final ElectionService electionService;
    private final AuditService auditService;

    public AdminController(UserService userService, UserRepository userRepository, ElectionService electionService, AuditService auditService) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.electionService = electionService;
        this.auditService = auditService;
    }

    @GetMapping("/manage")
    public String manage(Model model) {
        model.addAttribute("users", userService.allUsers());
        model.addAttribute("elections", electionService.findAll());
        model.addAttribute("auditLogs", auditService.latest());
        return "admin-manage";
    }

    @PostMapping("/users")
    public String createUser(@RequestParam @NotBlank String fullName,
                             @RequestParam @NotBlank String username,
                             @RequestParam @Email String email,
                             @RequestParam @NotBlank String password,
                             @RequestParam Role role,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.createUser(fullName, username, email, password, role, authentication.getName());
            redirectAttributes.addFlashAttribute("success", "User created successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/manage";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, Authentication authentication) {
        userService.toggleUser(id, authentication.getName());
        return "redirect:/admin/manage";
    }

    @PostMapping("/elections")
    public String createElection(@RequestParam String title,
                                 @RequestParam String description,
                                 Authentication authentication) {
        electionService.createElection(title, description, authentication.getName());
        return "redirect:/admin/manage";
    }

    @PostMapping("/elections/{id}/candidate")
    public String addCandidate(@PathVariable Long id,
                               @RequestParam String name,
                               @RequestParam String manifesto,
                               @RequestParam String department,
                               Authentication authentication) {
        electionService.addCandidate(id, name, manifesto, department, authentication.getName());
        return "redirect:/admin/manage";
    }

    @PostMapping("/elections/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam ElectionStatus status,
                               Authentication authentication) {
        electionService.changeStatus(id, status, authentication.getName());
        return "redirect:/admin/manage";
    }
}
