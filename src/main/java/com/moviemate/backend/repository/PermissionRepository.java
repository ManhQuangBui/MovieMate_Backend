package com.moviemate.backend.repository;
import com.moviemate.backend.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
public interface PermissionRepository extends JpaRepository<Permission, Integer> {
    List<Permission> findAllByOrderByModuleAscCodeAsc();
    List<Permission> findByPermissionIdIn(Collection<Integer> permissionIds);
}