package com.securevote.mvp.service;

import com.securevote.mvp.model.*;
import com.securevote.mvp.repo.CandidateRepository;
import com.securevote.mvp.repo.ElectionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ElectionService {
    private final ElectionRepository electionRepository;
    private final CandidateRepository candidateRepository;
    private final AuditService auditService;

    public ElectionService(ElectionRepository electionRepository, CandidateRepository candidateRepository, AuditService auditService) {
        this.electionRepository = electionRepository;
        this.candidateRepository = candidateRepository;
        this.auditService = auditService;
    }

    public List<Election> findAll() {
        return electionRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Election> findOpenElections() {
        return electionRepository.findByStatusOrderByCreatedAtDesc(ElectionStatus.OPEN);
    }

    public Election createElection(String title, String description, String actor) {
        Election election = new Election();
        election.setTitle(title);
        election.setDescription(description);
        Election saved = electionRepository.save(election);
        auditService.log(actor, "ELECTION_CREATED", "Election " + title + " created");
        return saved;
    }

    public void addCandidate(Long electionId, String name, String manifesto, String department, String actor) {
        Election election = electionRepository.findById(electionId).orElseThrow();
        Candidate candidate = new Candidate();
        candidate.setName(name);
        candidate.setManifesto(manifesto);
        candidate.setDepartment(department);
        candidate.setElection(election);
        candidateRepository.save(candidate);
        auditService.log(actor, "CANDIDATE_ADDED", "Added candidate " + name + " to election " + election.getTitle());
    }

    public void changeStatus(Long electionId, ElectionStatus status, String actor) {
        Election election = electionRepository.findById(electionId).orElseThrow();
        election.setStatus(status);
        if (status == ElectionStatus.OPEN && election.getStartTime() == null) {
            election.setStartTime(LocalDateTime.now());
        }
        if (status == ElectionStatus.CLOSED) {
            election.setEndTime(LocalDateTime.now());
        }
        electionRepository.save(election);
        auditService.log(actor, "ELECTION_STATUS_CHANGED", election.getTitle() + " -> " + status);
    }

    public Election getElection(Long id) {
        return electionRepository.findById(id).orElseThrow();
    }
}
