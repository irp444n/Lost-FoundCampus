package com.lostfound.campus.repository;
import com.lostfound.campus.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    boolean existsByLostIdAndFoundId(Long lost, Long found);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Claim c where c.id = :id")
    Optional<Claim> lockById(@Param("id") Long id);
    @Query("select c from Claim c where c.lost.owner.idPengguna = :user or c.found.owner.idPengguna = :user")
    Page<Claim> forUser(@Param("user") Long user, Pageable page);
    Page<Claim> findByStatus(ClaimStatus status, Pageable page);
    long countByStatus(ClaimStatus status);
    @Query("select (count(c) > 0) from Claim c where (c.lost.id = :report or c.found.id = :report) and (c.lost.owner.idPengguna = :user or c.found.owner.idPengguna = :user) and c.status in (com.lostfound.campus.model.ClaimStatus.APPROVED, com.lostfound.campus.model.ClaimStatus.COMPLETED)")
    boolean canReadClosedReport(@Param("report") Long report, @Param("user") Long user);
}
