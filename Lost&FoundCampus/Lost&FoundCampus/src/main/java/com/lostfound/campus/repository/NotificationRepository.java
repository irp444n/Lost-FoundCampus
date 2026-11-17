package com.lostfound.campus.repository;
import com.lostfound.campus.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByUserIdPenggunaOrderByCreatedAtDesc(Long user, Pageable page);
    long countByUserIdPenggunaAndReadFalse(Long user);
    @Modifying @Query("update Notification n set n.read = true where n.user.idPengguna = :user")
    void markAllRead(@Param("user") Long user);
}
