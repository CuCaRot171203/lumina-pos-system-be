package com.pos_system.core.entities;

import java.time.LocalDateTime;
import java.util.Set;

import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "users")
@Getter @Setter
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String username;
	private String password;

    private String email;
    private String phone;
    private String address;

    @Column(name = "social_link")
    private String socialLink;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;
}
