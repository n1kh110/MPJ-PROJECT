package com.securevote.mvp.controller;

import com.securevote.mvp.model.User;
import com.securevote.mvp.repo.UserRepository;
import com.securevote.mvp.service.ElectionService;
import com.securevote.mvp.service.VotingService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vote")
public class VoteController {
    private final ElectionService electionService;
    private final VotingService votingService;
    private final UserRepository userRepository;

    public VoteController(ElectionService electionService, VotingService votingService, UserRepository userRepository) {
        this.electionService = electionService;
        this.votingService = votingService;
        this.userRepository = userRepository;
    }

    @GetMapping("/election/{id}")
    public String votePage(@PathVariable Long id, Authentication authentication, Model model) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        model.addAttribute("election", electionService.getElection(id));
        model.addAttribute("alreadyVoted", votingService.hasVoted(user.getId(), id));
        return "vote-page";
    }

    @PostMapping("/election/{id}")
    public String castVote(@PathVariable Long id,
                           @RequestParam Long candidateId,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
            votingService.castVote(user, id, candidateId);
            redirectAttributes.addFlashAttribute("success", "Vote submitted securely.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/results/{id}")
    public String results(@PathVariable Long id, Model model) {
        model.addAttribute("election", electionService.getElection(id));
        model.addAttribute("results", votingService.getResults(id));
        model.addAttribute("totalVotes", votingService.totalVotes(id));
        return "results";
    }
}
