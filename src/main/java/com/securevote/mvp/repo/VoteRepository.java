package com.securevote.mvp.repo;

import com.securevote.mvp.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    Optional<Vote> findByUserIdAndElectionId(Long userId, Long electionId);
    long countByElectionId(Long electionId);

    @Query("select v.candidate.name, count(v) from Vote v where v.election.id = :electionId group by v.candidate.name order by count(v) desc")
    List<Object[]> getResults(Long electionId);

    List<Vote> findTop20ByOrderByCastAtDesc();
}
