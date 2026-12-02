package com.example.admin.repository;

import com.example.admin.entity.AdminPasswordOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AdminPasswordOtpRepository extends JpaRepository<AdminPasswordOtp, UUID> {

    Optional<AdminPasswordOtp> findByIdAndAdminId(UUID id, UUID adminId);

    @Modifying
    @Query("UPDATE AdminPasswordOtp apo SET apo.status = :expiredStatus WHERE apo.adminId = :adminId AND apo.status = :pendingStatus")
    int expirePendingOtpSessionsForAdmin(@Param("adminId") UUID adminId,
                                         @Param("expiredStatus") AdminPasswordOtp.Status expiredStatus,
                                         @Param("pendingStatus") AdminPasswordOtp.Status pendingStatus);

    default int expirePendingOtpSessionsForAdmin(UUID adminId) {
        return expirePendingOtpSessionsForAdmin(adminId, AdminPasswordOtp.Status.EXPIRED, AdminPasswordOtp.Status.PENDING);
    }
}
