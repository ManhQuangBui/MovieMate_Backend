package com.moviemate.backend.repository;

import com.moviemate.backend.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {

    Optional<Role> findByCodeIgnoreCase(String code);

    // JOIN FETCH để tải luôn permissions trong 1 câu SQL, tránh N+1 khi liệt kê role.
    @Query("""
        SELECT DISTINCT r
        FROM Role r
        LEFT JOIN FETCH r.permissions
        ORDER BY r.roleId ASC
    """)
    List<Role> findAllWithPermissions();

    @Query("""
        SELECT r
        FROM Role r
        LEFT JOIN FETCH r.permissions
        WHERE r.roleId = :roleId
    """)
    Optional<Role> findByIdWithPermissions(@Param("roleId") Integer roleId);
}