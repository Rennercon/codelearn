package md.usm.codelearn.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import md.usm.codelearn.dto.AuthDto.*;
import md.usm.codelearn.entity.User;
import md.usm.codelearn.service.AuthService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/settings")
    public SettingsResponse settings() {
        return new SettingsResponse(authService.isTeacherRegistrationAllowed());
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal User user) {
        return UserResponse.from(user);
    }
}
