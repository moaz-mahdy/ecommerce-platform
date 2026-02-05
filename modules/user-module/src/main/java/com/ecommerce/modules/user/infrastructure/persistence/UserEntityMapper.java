package com.ecommerce.modules.user.infrastructure.persistence;

import com.ecommerce.modules.user.domain.model.User;
import com.ecommerce.modules.user.domain.model.Role;
import com.ecommerce.shared.domain.valueobject.Email;
import com.ecommerce.shared.domain.valueobject.PhoneNumber;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class UserEntityMapper {

    public UserEntity toEntity(User user) {
        if (user == null) {
            return null;
        }

        UserEntity entity = new UserEntity();

        entity.setId(user.getId());
        entity.setFirstName(user.getFirstName());
        entity.setLastName(user.getLastName());
        entity.setPasswordHash(user.getPasswordHash());
        entity.setStatus(user.getStatus());
        entity.setVerificationToken(user.getVerificationToken());
        entity.setVerificationTokenExpiresAt(user.getVerificationTokenExpiresAt());
        entity.setLastLoginAt(user.getLastLoginAt());

        if (user.getEmail() != null) {
            entity.setEmail(user.getEmail().value());
        }

        if (user.getPhoneNumber() != null) {
            entity.setPhoneCountryCode(user.getPhoneNumber().countryCode());
            entity.setPhoneNumber(user.getPhoneNumber().number());
        }

        entity.setRolesFromSet(user.getRoles());

        return entity;
    }

    public User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }

        Email email = entity.getEmail() != null
                ? new Email(entity.getEmail())
                : null;

        PhoneNumber phoneNumber =
                entity.getPhoneCountryCode() != null && entity.getPhoneNumber() != null
                        ? new PhoneNumber(
                        entity.getPhoneCountryCode(),
                        entity.getPhoneNumber()
                )
                        : null;

        Set<Role> roles = entity.getRolesAsSet();

        return User.reconstitute(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                email,
                phoneNumber,
                entity.getPasswordHash(),
                roles,
                entity.getStatus(),
                entity.getVerificationToken(),
                entity.getVerificationTokenExpiresAt(),
                entity.getLastLoginAt()
        );
    }

    public void updateEntity(User user, UserEntity entity) {
        if (user == null || entity == null) {
            return;
        }

        entity.setFirstName(user.getFirstName());
        entity.setLastName(user.getLastName());
        entity.setPasswordHash(user.getPasswordHash());
        entity.setStatus(user.getStatus());
        entity.setVerificationToken(user.getVerificationToken());
        entity.setVerificationTokenExpiresAt(user.getVerificationTokenExpiresAt());
        entity.setLastLoginAt(user.getLastLoginAt());

        if (user.getEmail() != null) {
            entity.setEmail(user.getEmail().value());
        }

        if (user.getPhoneNumber() != null) {
            entity.setPhoneCountryCode(user.getPhoneNumber().countryCode());
            entity.setPhoneNumber(user.getPhoneNumber().number());
        }

        entity.setRolesFromSet(user.getRoles());
    }
}
