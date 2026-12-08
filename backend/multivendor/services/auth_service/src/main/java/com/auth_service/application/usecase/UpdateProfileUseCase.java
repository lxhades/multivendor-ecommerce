package com.auth_service.application.usecase;

import com.auth_service.application.command.UpdateProfileCommand;
import com.auth_service.application.port.in.CurrentUserResult;
import com.auth_service.application.port.out.UserRepository;
import com.auth_service.domain.model.aggregate.User;
import com.auth_service.domain.model.vo.Phone;
import com.auth_service.domain.model.vo.UserId;
import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateProfileUseCase {

    private final UserRepository userRepository;

    public UpdateProfileUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public CurrentUserResult execute(UpdateProfileCommand command) {
        User user = userRepository.findById(UserId.of(UUID.fromString(command.userId())))
                .orElseThrow(() -> new DomainException(ErrorCode.USER_NOT_FOUND));

        user.updateProfile(command.fullName(), Phone.of(command.phone()), command.avatarUrl());
        return GetCurrentUserUseCase.toResult(userRepository.save(user));
    }
}
