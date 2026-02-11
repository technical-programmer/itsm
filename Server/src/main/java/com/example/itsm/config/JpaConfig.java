package com.example.itsm.config;

import com.example.itsm.model.User;
import com.example.itsm.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaConfig {

    private final UserRepository userRepository;


    private final ThreadLocal<Boolean> inAuditQuery = ThreadLocal.withInitial(() -> false);

    public JpaConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Bean
    public AuditorAware<Long> auditorProvider() {
        return () -> {
            // Circuit breaker: prevent recursion
            if (inAuditQuery.get()) {
                return Optional.empty();
            }

            try {
                inAuditQuery.set(true);

                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

                if (authentication == null || !authentication.isAuthenticated() ||
                        authentication.getPrincipal().equals("anonymousUser")) {
                    return Optional.empty();
                }

                String email;
                Object principal = authentication.getPrincipal();

                if (principal instanceof UserDetails) {
                    email = ((UserDetails) principal).getUsername();
                } else {
                    email = principal.toString();
                }


                return userRepository.findByEmail(email).map(User::getUser_id);

            } finally {

                inAuditQuery.set(false);
            }
        };
    }
}