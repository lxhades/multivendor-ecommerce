package com.auth_service.application.usecase;

import com.auth_service.application.port.out.UserRepository;
import com.auth_service.domain.model.vo.Email;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResendEmailVerificationUseCase {

    private final UserRepository userRepository;
    private final SendEmailVerificationUseCase sendEmailVerification;

    public ResendEmailVerificationUseCase(UserRepository userRepository,
                                          SendEmailVerificationUseCase sendEmailVerification) {
        this.userRepository = userRepository;
        this.sendEmailVerification = sendEmailVerification;
    }

    /** Email chưa đăng ký bị bỏ qua im lặng để không lộ thông tin tài khoản. */
    @Transactional(readOnly = true)
    public void execute(String email) {
        userRepository.findByEmail(Email.of(email)).ifPresent(sendEmailVerification::send);
    }
}
