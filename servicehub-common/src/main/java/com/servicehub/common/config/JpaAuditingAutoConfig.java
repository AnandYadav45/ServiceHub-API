package com.servicehub.common.config;

import com.servicehub.common.security.CurrentUser;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@AutoConfiguration
@ConditionalOnClass(AuditorAware.class)
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class JpaAuditingAutoConfig {

//    @Bean
//    @ConditionalOnMissingBean(name = "auditorAware")
//    public AuditorAware<String> auditorAware() {
//        return () -> Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
//                .filter(Authentication::isAuthenticated)
//                .filter(a -> !(a instanceof AnonymousAuthenticationToken))
//                .map(Authentication::getName)   // make sure your JWT filter sets the numeric user id as the principal name
//                .or(() -> Optional.of("System"));
//    }

    @Bean
    @ConditionalOnMissingBean(name = "auditorAware")
    public AuditorAware<String> auditorAware() {
        return () -> {
            Long userId = CurrentUser.getUserId();

            return userId != null
                    ? Optional.of(userId.toString())
                    : Optional.of("SYSTEM");
        };
    }
}
