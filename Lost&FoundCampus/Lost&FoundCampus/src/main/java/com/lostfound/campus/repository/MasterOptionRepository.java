package com.lostfound.campus.repository;
import com.lostfound.campus.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface MasterOptionRepository extends JpaRepository<MasterOption, Long> {
    List<MasterOption> findByKindAndActiveTrueOrderByName(String kind);
    List<MasterOption> findAllByOrderByKindAscNameAsc();
}
