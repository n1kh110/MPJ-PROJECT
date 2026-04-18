package com.securevote.mvp.config;

import com.securevote.mvp.model.Election;
import com.securevote.mvp.model.Role;
import com.securevote.mvp.service.ElectionService;
import com.securevote.mvp.service.UserService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder {
    private final UserService userService;
    private final ElectionService electionService;

    public DataSeeder(UserService userService, ElectionService electionService) {
        this.userService = userService;
        this.electionService = electionService;
    }

    @PostConstruct
    public void seed() {
        if (userService.allUsers().isEmpty()) {
            userService.createUser("System Admin", "admin", "admin@securevote.dev", "admin123", Role.ADMIN, "system");
            userService.createUser("Rahul Sharma", "rahul", "rahul@securevote.dev", "voter123", Role.VOTER, "system");
            userService.createUser("Aditi Verma", "aditi", "aditi@securevote.dev", "voter123", Role.VOTER, "system");
            userService.createUser("Audit Officer", "auditor", "auditor@securevote.dev", "audit123", Role.AUDITOR, "system");

            Election election = electionService.createElection("Student Council President 2026", "Campus-wide election with secure one-person-one-vote workflow.", "system");
            electionService.addCandidate(election.getId(), "Riya Kulkarni", "Transparent student governance and faster issue resolution.", "Engineering", "system");
            electionService.addCandidate(election.getId(), "Arjun Mehta", "Events, placements, and better academic support.", "Management", "system");
        }
    }
}
