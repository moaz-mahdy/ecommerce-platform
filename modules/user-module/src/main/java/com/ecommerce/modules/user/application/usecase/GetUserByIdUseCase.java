package com.ecommerce.modules.user.application.usecase;

import com.ecommerce.modules.user.application.dto.UserDto;
import com.ecommerce.modules.user.application.mapper.UserMapper;
import com.ecommerce.modules.user.domain.model.User;
import com.ecommerce.modules.user.domain.repository.UserRepository;
import com.ecommerce.shared.application.usecase.UseCase;
import com.ecommerce.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class GetUserByIdUseCase {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserDto execute(String userId) {
        log.debug("Getting user by ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User", userId));

        return userMapper.toDto(user);
    }
}
