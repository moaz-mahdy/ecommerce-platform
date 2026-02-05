package com.ecommerce.modules.user.infrastructure.persistence;

import com.ecommerce.modules.user.domain.model.User;
import com.ecommerce.modules.user.domain.repository.UserRepository;
import com.ecommerce.shared.domain.valueobject.Email;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Slf4j // to add logging capabilities
@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final UserEntityMapper mapper;

    @Override
    public User save(User user) {
        log.debug("Saving user: {}", user.getId());

        UserEntity entity;

        if (user.getId() != null && jpaRepository.existsById(user.getId())) {
            entity = jpaRepository.findById(user.getId()).orElseThrow();
            mapper.updateEntity(user, entity);
        } else {
            entity = mapper.toEntity(user);
        }
        UserEntity saved = jpaRepository.save(entity);

        log.debug("User saved successfully: {}", saved.getId());

        return mapper.toDomain(saved);
    }

    @Override
    public Optional<User> findById(String id) {
        log.debug("Finding user by ID: {}", id);

        return jpaRepository.findById(id).map(entity -> {
            log.debug("User found: {}", id);
            return mapper.toDomain(entity);
        });
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        log.debug("Finding user by email: {}", email.value());

        return jpaRepository.findByEmail(email.value()).map(entity -> {
            log.debug("User found with email: {}", email.value());
            return mapper.toDomain(entity);
        });
    }

    @Override
    public boolean existsByEmail(Email email) {
        log.debug("Checking if email exists: {}", email.value());

        boolean exists = jpaRepository.existsByEmail(email.value());

        log.debug("Email {} exists: {}", email.value(), exists);

        return exists;
    }

    @Override
    public Optional<User> findByVerificationToken(String token) {
        log.debug("Finding user by verification token: {}...", token.substring(0, 8));

        return jpaRepository.findByVerificationToken(token).map(entity -> {
            log.debug("User found with verification token");
            return mapper.toDomain(entity);
        });
    }
}
