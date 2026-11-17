package com.lostfound.campus.repository;
import com.lostfound.campus.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface PenggunaRepository extends JpaRepository<Pengguna, Long> {
    Optional<Pengguna> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<Pengguna> findByRole(String role);
}
