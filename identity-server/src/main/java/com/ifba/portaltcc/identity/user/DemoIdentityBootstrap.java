package com.ifba.portaltcc.identity.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "identity.bootstrap.enabled", havingValue = "true")
public class DemoIdentityBootstrap implements ApplicationRunner {

    private static final DemoIdentity COORDINATOR = new DemoIdentity(
            "11111111-1111-4111-8111-111111111111",
            "coordenador@example.com",
            "Coordenador Demo");
    private static final DemoIdentity ADVISOR = new DemoIdentity(
            "22222222-2222-4222-8222-222222222222",
            "orientador@example.com",
            "Orientador Demo");
    private static final DemoIdentity STUDENT = new DemoIdentity(
            "33333333-3333-4333-8333-333333333333",
            "orientando1@example.com",
            "Orientando Demo 1");

    private final IdentityUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String coordinatorPassword;
    private final String advisorPassword;
    private final String studentPassword;

    public DemoIdentityBootstrap(
            IdentityUserRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${identity.bootstrap.coordinator-password}") String coordinatorPassword,
            @Value("${identity.bootstrap.advisor-password}") String advisorPassword,
            @Value("${identity.bootstrap.student-password}") String studentPassword) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.coordinatorPassword = coordinatorPassword;
        this.advisorPassword = advisorPassword;
        this.studentPassword = studentPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        createIfMissing(COORDINATOR, coordinatorPassword);
        createIfMissing(ADVISOR, advisorPassword);
        createIfMissing(STUDENT, studentPassword);
    }

    private void createIfMissing(DemoIdentity identity, String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalStateException("As senhas de bootstrap devem ser informadas por variáveis de ambiente");
        }
        if (repository.existsBySubject(identity.subject())) {
            return;
        }
        repository.save(new IdentityUser(
                identity.subject(),
                identity.email(),
                identity.displayName(),
                passwordEncoder.encode(rawPassword)));
    }

    private record DemoIdentity(String subject, String email, String displayName) {
    }
}
