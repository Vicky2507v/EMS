package org.example.ems.Repository;

import org.example.ems.Entity.PasswordResetRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetRequestRepository extends JpaRepository<PasswordResetRequest, Long> {
    Optional<PasswordResetRequest> findByRequestId(String requestId);
    Optional<PasswordResetRequest> findByResetTokenHash(String resetTokenHash);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from PasswordResetRequest r join fetch r.user where r.requestId = :requestId")
    Optional<PasswordResetRequest> lockByRequestId(@Param("requestId") String requestId);
    Optional<PasswordResetRequest> findTopByUser_IdAndConsumedAtIsNullOrderByCreatedAtDesc(Long userId);
    long countByUser_IdAndCreatedAtAfter(Long userId, LocalDateTime since);
    @org.springframework.data.jpa.repository.Modifying
    @Query("update PasswordResetRequest r set r.consumedAt = :now where r.user.id = :userId and r.consumedAt is null")
    int invalidateAllForUser(@Param("userId") Long userId, @Param("now") LocalDateTime now);
}
