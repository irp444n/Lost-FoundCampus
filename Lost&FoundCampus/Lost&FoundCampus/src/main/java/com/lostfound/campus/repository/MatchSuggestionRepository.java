package com.lostfound.campus.repository;
import com.lostfound.campus.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface MatchSuggestionRepository extends JpaRepository<MatchSuggestion, Long> {
    Optional<MatchSuggestion> findByLostIdAndFoundId(Long lost, Long found);
    void deleteByLostIdOrFoundId(Long lost, Long found);
    @Query("select m from MatchSuggestion m where (m.lost.id = :id or m.found.id = :id) and m.lost.status = com.lostfound.campus.model.ReportStatus.OPEN and m.found.status = com.lostfound.campus.model.ReportStatus.OPEN order by m.score desc")
    List<MatchSuggestion> forReport(@Param("id") Long id, Pageable page);
}
