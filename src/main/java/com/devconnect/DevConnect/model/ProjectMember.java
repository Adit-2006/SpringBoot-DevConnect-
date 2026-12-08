
package com.devconnect.DevConnect.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;



/**
 * ProjectMember
 */
@Entity
@Table(
    name = "project_members",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"developer_id", "project_id"},
        name = "developer_project_uc"
    )
)

public class ProjectMember {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "developer_id", nullable = false)
    private Developer developer;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private ProjectMemberRole role;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    
}