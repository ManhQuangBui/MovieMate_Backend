package com.moviemate.backend.repository;

import com.moviemate.backend.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Integer> {

    // Lấy danh sách role + rạp của 1 user (phải dùng LEFT JOIN FETCH cho cinema vì cinema có thể NULL).
    @Query("""
        SELECT ur
        FROM UserRole ur
        JOIN FETCH ur.role r
        LEFT JOIN FETCH ur.cinema c
        WHERE ur.user.userId = :userId
        ORDER BY ur.userRoleId ASC
    """)
    List<UserRole> findByUserIdWithRoleAndCinema(@Param("userId") Integer userId);

    // Tải role cho cả 1 trang user cùng lúc (chống N+1 khi trả danh sách GET /api/admin/users).
    @Query("""
        SELECT ur
        FROM UserRole ur
        JOIN FETCH ur.role r
        LEFT JOIN FETCH ur.cinema c
        WHERE ur.user.userId IN :userIds
        ORDER BY ur.userRoleId ASC
    """)
    List<UserRole> findByUserIdsWithRoleAndCinema(@Param("userIds") Collection<Integer> userIds);

    // 2 query nhẹ dành riêng cho JWT / Spring Security: chỉ lấy chuỗi code, không cần load cả entity.
    @Query("""
        SELECT DISTINCT r.code
        FROM UserRole ur
        JOIN ur.role r
        WHERE ur.user.userId = :userId
    """)
    List<String> findRoleCodesByUserId(@Param("userId") Integer userId);

    @Query("""
        SELECT DISTINCT p.code
        FROM UserRole ur
        JOIN ur.role r
        JOIN r.permissions p
        WHERE ur.user.userId = :userId
    """)
    List<String> findPermissionCodesByUserId(@Param("userId") Integer userId);

    boolean existsByUser_UserIdAndRole_CodeIgnoreCase(Integer userId, String roleCode);

    void deleteByUser_UserId(Integer userId);
}