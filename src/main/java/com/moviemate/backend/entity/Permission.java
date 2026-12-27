package com.moviemate.backend.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
@Entity
@Table(name = "permissions")
@Getter
@Setter
@NoArgsConstructor
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "permission_id")
    private Integer permissionId;
    @Column(name = "code", nullable = false, unique = true, length = 80)
    private String code;
    @Column(name = "module", nullable = false, length = 50)
    private String module;
    @Column(name = "description", length = 255)
    private String description;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}