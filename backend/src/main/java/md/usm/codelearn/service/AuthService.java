package md.usm.codelearn.service;

import lombok.RequiredArgsConstructor;
import md.usm.codelearn.dto.AuthDto.*;
import md.usm.codelearn.entity.User;
import md.usm.codelearn.repository.UserRepository;
import md.usm.codelearn.security.JwtService;
import md.usm.codelearn.entity.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${app.registration.allow-teacher}")
    private boolean allowTeacherRegistration;

    public boolean isTeacherRegistrationAllowed() {
        return allowTeacherRegistration;
    }

    public AuthResponse register(RegisterRequest request) {
        if (request.role() == Role.TEACHER && !allowTeacherRegistration) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Регистрация преподавателей закрыта");
        }
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Пользователь с таким email уже существует");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        userRepository.save(user);

        return new AuthResponse(jwtService.generateToken(user), UserResponse.from(user));
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Неверный email или пароль"));

        return new AuthResponse(jwtService.generateToken(user), UserResponse.from(user));
    }
}
