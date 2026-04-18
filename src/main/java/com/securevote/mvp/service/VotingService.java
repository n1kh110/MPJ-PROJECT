package com.securevote.mvp.service;

import com.securevote.mvp.model.*;
import com.securevote.mvp.repo.CandidateRepository;
import com.securevote.mvp.repo.ElectionRepository;
import com.securevote.mvp.repo.VoteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class VotingService {
    private final VoteRepository voteRepository;
    private final ElectionRepository electionRepository;
    private final CandidateRepository candidateRepository;
    private final HashService hashService;
    private final AuditService auditService;

    public VotingService(VoteRepository voteRepository, ElectionRepository electionRepository, CandidateRepository candidateRepository,
                         HashService hashService, AuditService auditService) {
        this.voteRepository = voteRepository;
        this.electionRepository = electionRepository;
        this.candidateRepository = candidateRepository;
        this.hashService = hashService;
        this.auditService = auditService;
    }

    public void castVote(User user, Long electionId, Long candidateId) {
        Election election = electionRepository.findById(electionId).orElseThrow();
        Candidate candidate = candidateRepository.findById(candidateId).orElseThrow();

        if (election.getStatus() != ElectionStatus.OPEN) {
            throw new IllegalStateException("Election is not open");
        }
        if (!candidate.getElection().getId().equals(electionId)) {
            throw new IllegalArgumentException("Candidate does not belong to selected election");
        }
        if (voteRepository.findByUserIdAndElectionId(user.getId(), electionId).isPresent()) {
            throw new IllegalStateException("You have already voted in this election");
        }

        Vote vote = new Vote();
        vote.setUser(user);
        vote.setElection(election);
        vote.setCandidate(candidate);
        vote.setCastAt(LocalDateTime.now());
        vote.setVoteHash(hashService.sha256(user.getUsername() + ":" + election.getTitle() + ":" + candidate.getName() + ":" + vote.getCastAt()));
        voteRepository.save(vote);
        auditService.log(user.getUsername(), "VOTE_CAST", "Vote cast in " + election.getTitle());
    }

    public boolean hasVoted(Long userId, Long electionId) {
        return voteRepository.findByUserIdAndElectionId(userId, electionId).isPresent();
    }

    public Map<String, Long> getResults(Long electionId) {
        List<Object[]> rows = voteRepository.getResults(electionId);
        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : rows) {
            result.put((String) row[0], (Long) row[1]);
        }
        return result;
    }

    public long totalVotes(Long electionId) {
        return voteRepository.countByElectionId(electionId);
    }

    public List<Vote> recentVotes() {
        return voteRepository.findTop20ByOrderByCastAtDesc();
    }
}
