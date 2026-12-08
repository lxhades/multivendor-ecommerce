package com.auth_service.adapters.in.web.controller;

import com.auth_service.adapters.in.web.dto.request.*;

import com.auth_service.application.command.*;
import com.auth_service.application.port.in.CurrentUserResult;
import com.auth_service.application.port.in.LoginUserResult;
import com.auth_service.application.port.in.RefreshTokenResult;
import com.auth_service.application.port.in.RegisterUserResult;
import com.auth_service.application.usecase.*;
import com.auth_service.domain.model.aggregate.User;
import com.common.dto.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUserUseCase loginUserUseCase;
    private final ForgotPasswordUseCase forgotPasswordUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final GetCurrentUserUseCase getCurrentUserUseCase;
    private final RegisterSellerUseCase registerSellerUseCase;
    private final UpdateProfileUseCase updateProfileUseCase;
    private final VerifyEmailUseCase verifyEmailUseCase;
    private final ResendEmailVerificationUseCase resendEmailVerificationUseCase;

    @GetMapping("/hello")
    public String hello(){
        return "hello";
    }
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterUserResult>> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterUserCommand command = new RegisterUserCommand(
                request.getEmail(),
                request.getPhone(),
                request.getPassword()
        );

        RegisterUserResult result = registerUserUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đăng ký thành công", result));
    }
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginUserResult>> login(
            @Valid @RequestBody LoginRequest request) {

        LoginUserCommand command = new LoginUserCommand(
                request.getEmail(),
                request.getPassword()
        );

        LoginUserResult result = loginUserUseCase.execute(command);

        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công", result));
    }


    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CurrentUserResult>> me(
            Authentication actor
    ) {
        CurrentUserResult result = getCurrentUserUseCase.execute(actor.getName());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // Người dùng tự sửa hồ sơ: tên, số điện thoại, ảnh đại diện
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<CurrentUserResult>> updateMe(
            Authentication actor,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        CurrentUserResult result = updateProfileUseCase.execute(new UpdateProfileCommand(
                actor.getName(),
                request.fullName(),
                request.phone(),
                request.avatarUrl()
        ));
        return ResponseEntity.ok(ApiResponse.success("Cập nhật hồ sơ thành công", result));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        verifyEmailUseCase.execute(new VerifyEmailCommand(request.email(), request.code()));
        return ResponseEntity.ok(ApiResponse.success("Xác thực email thành công", null));
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<ApiResponse<Void>> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request) {
        resendEmailVerificationUseCase.execute(request.email());
        return ResponseEntity.ok(ApiResponse.success(
                "Nếu email hợp lệ và chưa xác thực, mã mới đã được gửi", null));
    }

    @PutMapping("/forgotpassword")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotpasswordRequest forgotpasswordRequest) {

        ForgotPasswordCommand command = new ForgotPasswordCommand(
                forgotpasswordRequest.getEmail()
        );

        forgotPasswordUseCase.execute(command);

        return ResponseEntity.ok(
                ApiResponse.success("Mật khẩu mới đã được gửi về mail của bạn", null)
        );
    }

    @PutMapping("/changepassword")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            Authentication actor,
            @Valid @RequestBody ChangePasswordRequest changePasswordRequest) {

        ChangePasswordCommand command = new ChangePasswordCommand(
                actor.getName(),
                changePasswordRequest.getOldPassword(),
                changePasswordRequest.getNewPassword()
        );

        changePasswordUseCase.execute(command);

        return ResponseEntity.ok(
                ApiResponse.success("Đổi mật khẩu thành công", null)
        );
    }

    @PostMapping("/refresh")
    public ApiResponse<RefreshTokenResult> refresh(
            @Valid @RequestBody RefreshTokenRequest refreshTokenRequest
    ) {
        RefreshTokenCommand command =
                new RefreshTokenCommand(refreshTokenRequest.refreshToken());

        RefreshTokenResult result =
                refreshTokenUseCase.execute(command);

        return ApiResponse.success(
                "Làm mới access token thành công",
                result
        );
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        LogoutCommand command =
                new LogoutCommand(request.refreshToken());

        logoutUseCase.execute(command);

        return ApiResponse.success(
                "Đăng xuất thành công",
                null
        );
    }

    @PostMapping("/me/register-seller")
    public ResponseEntity<ApiResponse<Void>> registerSeller(Authentication actor) {

        UUID userId = UUID.fromString(actor.getName());


        registerSellerUseCase.RegisterSeller(userId);

  
        return ResponseEntity.ok(ApiResponse.success("Đăng ký Seller thành công", null));
    }
}