package com.moviemate.backend.repository;

import com.moviemate.backend.dto.response.UserAdminListResponse;
import com.moviemate.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmailAndDeletedAtIsNull(String email);

    boolean existsByEmailAndDeletedAtIsNull(String email);
    boolean existsByPhoneAndDeletedAtIsNull(String phone);
    boolean existsByPhoneAndUserIdNotAndDeletedAtIsNull(String phone, Integer userId);

    @Query(
            value = """
                SELECT new com.moviemate.backend.dto.response.UserAdminListResponse(
                    u.userId, u.fullname, u.email, u.phone,
                    u.status, u.createdAt, u.updatedAt
                )
                FROM User u
                WHERE u.deletedAt IS NULL
                  AND (
                        :role = ''
                     OR EXISTS (
                            SELECT 1
                            FROM UserRole ur
                            JOIN ur.role r
                            WHERE ur.user = u
                              AND LOWER(r.code) = :role
                        )
                  )
                  AND (:status = '' OR u.status = :status)
                  AND u.createdAt >= :createdFrom
                  AND u.createdAt < :createdToExclusive
                  AND (
                        LOWER(u.fullname) LIKE :keyword
                     OR LOWER(u.email) LIKE :keyword
                     OR LOWER(COALESCE(u.phone, '')) LIKE :keyword
                  )
            """,
            countQuery = """
                SELECT COUNT(u)
                FROM User u
                WHERE u.deletedAt IS NULL
                  AND (
                        :role = ''
                     OR EXISTS (
                            SELECT 1
                            FROM UserRole ur
                            JOIN ur.role r
                            WHERE ur.user = u
                              AND LOWER(r.code) = :role
                        )
                  )
                  AND (:status = '' OR u.status = :status)
                  AND u.createdAt >= :createdFrom
                  AND u.createdAt < :createdToExclusive
                  AND (
                        LOWER(u.fullname) LIKE :keyword
                     OR LOWER(u.email) LIKE :keyword
                     OR LOWER(COALESCE(u.phone, '')) LIKE :keyword
                  )
            """
    )
    Page<UserAdminListResponse> searchAdminUsers(
            @Param("role") String role,
            @Param("status") String status,
            @Param("keyword") String keyword,
            @Param("createdFrom") LocalDateTime createdFrom,
            @Param("createdToExclusive") LocalDateTime createdToExclusive,
            Pageable pageable
    );
}
