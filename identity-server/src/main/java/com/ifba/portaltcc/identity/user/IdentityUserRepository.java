package com.ifba.portaltcc.identity.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IdentityUserRepository extends JpaRepository<IdentityUser, Long> {

    Optional<IdentityUser> findByEmailIgnoreCase(String email);

    boolean existsBySubject(String subject);
}
