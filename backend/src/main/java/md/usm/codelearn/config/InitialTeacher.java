package md.usm.codelearn.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import md.usm.codelearn.entity.Role;
import md.usm.codelearn.entity.User;
import md.usm.codelearn.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// создаёт аккаунт преподавателя при первом запуске, если он задан в настройках
@Slf4j
@Component
@RequiredArgsConstructor
public class InitialTeacher implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.initial-teacher.name}")
    private String name;

    @Value("${app.initial-teacher.email}")
    private String email;

    @Value("${app.initial-teacher.password}")
    private String password;

    @Override
    public void run(String... args) {
        if (email == null || email.isBlank()) {
            return;
        }
        String normalized = email.trim().toLowerCase();
        if (userRepository.existsByEmail(normalized)) {
            return;
        }
        if (password == null || password.length() < 6) {
            log.warn("Пароль преподавателя не задан или короче 6 символов, аккаунт не создан");
            return;
        }

        User user = new User();
        user.setName(name);
        user.setEmail(normalized);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(Role.TEACHER);
        userRepository.save(user);
        log.info("Создан аккаунт преподавателя {}", normalized);
    }
}
