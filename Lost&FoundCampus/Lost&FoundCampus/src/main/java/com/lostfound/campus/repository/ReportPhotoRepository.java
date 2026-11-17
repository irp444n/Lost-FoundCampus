package com.lostfound.campus.repository;
import com.lostfound.campus.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface ReportPhotoRepository extends JpaRepository<ReportPhoto, Long> {
    @Query("select p.id from ReportPhoto p where p.report.id = :id order by p.id")
    List<Long> idsForReport(@Param("id") Long id);
}
