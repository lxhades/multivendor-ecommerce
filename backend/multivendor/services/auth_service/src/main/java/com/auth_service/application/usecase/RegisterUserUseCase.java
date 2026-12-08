package com.auth_service.application.usecase;

import com.common.exception.DomainException;
import com.common.exception.ErrorCode;
import com.auth_service.application.command.RegisterUserCommand;
import com.auth_service.application.port.in.RegisterUserResult;
import com.auth_service.application.port.out.PasswordHasher;
import com.auth_service.application.port.out.UserRepository;
import com.auth_service.domain.model.aggregate.User;
import com.auth_service.domain.model.vo.Email;
import com.auth_service.domain.model.vo.PasswordHash;
import com.auth_service.domain.model.vo.Phone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterUserUseCase {

    private static final Logger log = LoggerFactory.getLogger(RegisterUserUseCase.class);

    private final PasswordHasher passwordHasher;
    private final UserRepository userRepository;
    private final SendEmailVerificationUseCase sendEmailVerification;
    private final boolean emailVerificationRequired;

    public RegisterUserUseCase(PasswordHasher passwordHasher,
                               UserRepository userRepository,
                               SendEmailVerificationUseCase sendEmailVerification,
                               @Value("${auth.email-verification.required:true}") boolean emailVerificationRequired) {
        this.passwordHasher = passwordHasher;
        this.userRepository = userRepository;
        this.sendEmailVerification = sendEmailVerification;
        this.emailVerificationRequired = emailVerificationRequired;
    }

    @Transactional
    public RegisterUserResult execute(RegisterUserCommand command) {
        Email email = Email.of(command.email());
        Phone phone = new Phone(command.phone());

        if (userRepository.findByEmail(email).isPresent()) {
            throw new DomainException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        PasswordHash passwordHash = passwordHasher.hash(command.password());
        User newUser = User.register(email, phone, passwordHash);
        if (!emailVerificationRequired) {
            newUser.markEmailVerified();
        }

        User savedUser;
        try {
            savedUser = userRepository.save(newUser);
        } catch (DataIntegrityViolationException e) {
            throw new DomainException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        if (emailVerificationRequired) {
            try {
                sendEmailVerification.send(savedUser);
            } catch (RuntimeException e) {
                // Không hủy đăng ký nếu gửi mail lỗi; người dùng gọi resend-verification để nhận lại mã.
                log.warn("Không gửi được mã xác thực email cho tài khoản mới: {}", e.getMessage());
            }
        }

        return new RegisterUserResult(
                savedUser.getUserId().value().toString(),
                savedUser.getEmail().getValue(),
                savedUser.getPhone().value(),
                savedUser.getStatus().toString(),
                savedUser.isEmailVerified()
        );
    }
}
