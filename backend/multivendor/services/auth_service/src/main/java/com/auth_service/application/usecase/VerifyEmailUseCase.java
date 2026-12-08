package com.auth_service.application.usecase;

import com.auth_service.application.command.VerifyEmailCommand;
import com.auth_service.application.port.out.EmailVerificationStore;
import com.auth_service.application.port.out.UserRepository;
import com.auth_service.domain.model.aggregate.User;
import com.auth_service.domain.model.vo.Email;
import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VerifyEmailUseCase {

    private final UserRepository userRepository;
    private final EmailVerificationStore store;

    public VerifyEmailUseCase(UserRepository userRepository, EmailVerificationStore store) {
        this.userRepository = userRepository;
        this.store = store;
    }

    @Transactional
    public void execute(VerifyEmailCommand command) {
        Email email = Email.of(command.email());
        // Email lạ trả cùng lỗi với mã sai để không lộ email nào đã đăng ký.
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new DomainException(ErrorCode.INVALID_OTP));
        if (user.isEmailVerified()) {
            throw new DomainException(ErrorCode.EMAIL_ALREADY_VERIFIED);
        }

        switch (store.verify(email, command.code())) {
            case INVALID -> throw new DomainException(ErrorCode.INVALID_OTP);
            case TOO_MANY_ATTEMPTS -> throw new DomainException(ErrorCode.OTP_TOO_MANY_ATTEMPTS);
            case OK -> {
                user.verifyEmail();
                userRepository.save(user);
            }
        }
    }
}
