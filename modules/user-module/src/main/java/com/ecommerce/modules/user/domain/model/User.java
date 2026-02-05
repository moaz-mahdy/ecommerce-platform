package com.ecommerce.modules.user.domain.model;

import com.ecommerce.modules.user.domain.event.UserRegisteredEvent;
import com.ecommerce.modules.user.domain.event.UserVerifiedEvent;
import com.ecommerce.shared.domain.exception.DomainException;
import com.ecommerce.shared.domain.model.AggregateRoot;
import com.ecommerce.shared.domain.valueobject.Email;
import com.ecommerce.shared.domain.valueobject.PhoneNumber;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends AggregateRoot<String> {

    @Setter(AccessLevel.PACKAGE)
    private String firstName;
    @Setter(AccessLevel.PACKAGE)
    private String lastName;
    @Setter(AccessLevel.PACKAGE)
    private Email email;
    @Setter(AccessLevel.PACKAGE)
    private PhoneNumber phoneNumber;
    @Setter(AccessLevel.PACKAGE)
    private String passwordHash;
    @Setter(AccessLevel.PACKAGE)
    private Set<Role> roles = new HashSet<>();
    @Setter(AccessLevel.PACKAGE)
    private UserStatus status;
    @Setter(AccessLevel.PACKAGE)
    private String verificationToken;
    @Setter(AccessLevel.PACKAGE)
    private Instant verificationTokenExpiresAt;
    @Setter(AccessLevel.PACKAGE)
    private Instant lastLoginAt;

    public static User create(
            String firstName,
            String lastName,
            Email email,
            PhoneNumber phoneNumber,
            String passwordHash,
            Role role
    ) {
        validateNotBlank(firstName, "First name is required");
        validateNotBlank(lastName, "Last name is required");

        if (email == null) {
            throw new DomainException("Email is required");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new DomainException("Password hash is required");
        }

        User user = new User();
        user.firstName = firstName.trim();
        user.lastName = lastName.trim();
        user.email = email;
        user.phoneNumber = phoneNumber;
        user.passwordHash = passwordHash;
        user.roles.add(role);
        user.status = UserStatus.PENDING_VERIFICATION;

        user.registerEvent(new UserRegisteredEvent(
                user.getId(),
                user.email.value(),
                user.getFullName()
        ));

        return user;
    }

    public static User reconstitute(
            String id,
            String firstName,
            String lastName,
            Email email,
            PhoneNumber phoneNumber,
            String passwordHash,
            Set<Role> roles,
            UserStatus status,
            String verificationToken,
            Instant verificationTokenExpiresAt,
            Instant lastLoginAt
    ) {
        User user = new User();
        user.setId(id);
        user.firstName = firstName;
        user.lastName = lastName;
        user.email = email;
        user.phoneNumber = phoneNumber;
        user.passwordHash = passwordHash;
        user.roles = roles;
        user.status = status;
        user.verificationToken = verificationToken;
        user.verificationTokenExpiresAt = verificationTokenExpiresAt;
        user.lastLoginAt = lastLoginAt;
        return user;
    }


    public String getFullName() {
        return firstName + " " + lastName;
    }

    public void verifyEmail(String token) {
        if (this.status != UserStatus.PENDING_VERIFICATION) {
            throw new DomainException("Account is not pending verification");
        }

        if (this.verificationToken == null ||
                !this.verificationToken.equals(token)) {
            throw new DomainException("Validation token is invalid");
        }

        if (Instant.now().isAfter(this.verificationTokenExpiresAt)) {
            throw new DomainException("Validation token has expired");
        }

        this.status = UserStatus.ACTIVE;
        this.verificationToken = null;
        this.verificationTokenExpiresAt = null;

        registerEvent(new UserVerifiedEvent(this.getId(), this.email.value()));
    }

    public void setVerificationToken(String token, Instant expiresAt) {
        this.verificationToken = token;
        this.verificationTokenExpiresAt = expiresAt;
    }

    public void recordLogin() {
        if (!this.status.canLogin()) {
            throw new DomainException("Account is not active" + this.status);
        }
        this.lastLoginAt = Instant.now();
    }

    public void addRole(Role role) {
        this.roles.add(role);
    }

    public void removeRole(Role role) {
        if (this.roles.size() == 1) {
            throw new DomainException("User must have at least one role");
        }
        this.roles.remove(role);
    }

    public boolean hasRole(Role role) {
        return this.roles.contains(role);
    }

    public void suspend() {
        if (this.status == UserStatus.BLOCKED) {
            throw new DomainException("Account is blocked and cannot be suspended");
        }
        this.status = UserStatus.SUSPENDED;
    }

    public void block() {
        this.status = UserStatus.BLOCKED;
    }

    public void activate() {
        if (this.status == UserStatus.PENDING_VERIFICATION) {
            throw new DomainException("Email verification is pending");
        }
        this.status = UserStatus.ACTIVE;
    }

    private static void validateNotBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new DomainException(message);
        }
    }
}
