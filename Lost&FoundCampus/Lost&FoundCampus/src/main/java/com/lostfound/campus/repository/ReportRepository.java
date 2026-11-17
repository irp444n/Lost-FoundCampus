package com.lostfound.campus.repository;
import com.lostfound.campus.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface ReportRepository extends JpaRepository<Report, Long>, JpaSpecificationExecutor<Report> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Report r where r.id = :id")
    Optional<Report> lockById(@Param("id") Long id);
    List<Report> findByOwnerIdPenggunaAndKindAndStatusOrderByCreatedAtDesc(Long ownerId, ReportKind kind, ReportStatus status);
    List<Report> findByKindAndStatus(ReportKind kind, ReportStatus status);
    long countByStatus(ReportStatus status);
    long countByKindAndStatus(ReportKind kind, ReportStatus status);
}
