package com.ecommerce.modules.user.infrastructure.persistence;

import com.ecommerce.modules.user.domain.model.Role;
import com.ecommerce.modules.user.domain.model.UserStatus;
import com.ecommerce.shared.infrastructure.persistence.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users", schema = "user_schema")
@Getter
@Setter
public class UserEntity extends BaseEntity {

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "phone_country_code", length = 10)
    private String phoneCountryCode;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "roles", nullable = false)
    private String roles;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private UserStatus status;

    @Column(name = "verification_token")
    private String verificationToken;

    @Column(name = "verification_token_expires_at")
    private Instant verificationTokenExpiresAt;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;
    
    public Set<Role> getRolesAsSet() {
        Set<Role> roleSet = new HashSet<>();
        if (roles != null && !roles.isBlank()) {
            String[] roleArray = roles.split(",");
            for (String role : roleArray) {
                roleSet.add(Role.valueOf(role.trim()));
            }
        }
        return roleSet;
    }

    /**
     * Helper method: Convert Set to roles string
     */
    public void setRolesFromSet(Set<Role> roleSet) {
        if (roleSet == null || roleSet.isEmpty()) {
            this.roles = "";
        } else {
            this.roles = String.join(",",
                    roleSet.stream()
                            .map(Role::name)
                            .toArray(String[]::new)
            );
        }
    }
}
