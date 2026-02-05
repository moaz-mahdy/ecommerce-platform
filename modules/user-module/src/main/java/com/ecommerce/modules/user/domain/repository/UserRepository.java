package com.ecommerce.modules.user.domain.repository;

import com.ecommerce.modules.user.domain.model.User;
import com.ecommerce.shared.domain.valueobject.Email;

import java.util.Optional;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(String id);

    Optional<User> findByEmail(Email email);

    boolean existsByEmail(Email email);

    Optional<User> findByVerificationToken(String token);
}
