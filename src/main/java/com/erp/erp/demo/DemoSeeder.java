package com.erp.erp.demo;

import com.erp.erp.partner.repository.PartnerRepository;
import com.erp.erp.product.repository.ProductRepository;
import com.erp.erp.user.entity.User;
import com.erp.erp.user.entity.UserRole;
import com.erp.erp.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

// The public demo (DEMO_ENABLED=true): a read-only account, and a small company to look at.
// One transaction: the demo is complete, or nothing is saved.
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnBooleanProperty("app.demo.enabled")
public class DemoSeeder implements ApplicationRunner {
    private static final String EMAIL = "demo@demo.com";
    private static final String PASSWORD = "demo1234";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PartnerRepository partnerRepository;
    private final ProductRepository productRepository;
    private final DemoCompany demoCompany;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        resetViewer();
        // never mix sample data with real data
        if (partnerRepository.count() == 0 && productRepository.count() == 0) {
            demoCompany.create();
            log.info("Demo company created");
        }
        log.info("Demo account ready: {} (read-only)", EMAIL);
    }

    // at every start: the account in the login page always works, and is never more than a viewer
    private void resetViewer() {
        User user = userRepository.findByEmail(EMAIL).orElseGet(User::new);
        user.setEmail(EMAIL);
        user.setFullName("Demo Visitor");
        user.setPasswordHash(passwordEncoder.encode(PASSWORD));
        user.setActive(true);
        user.getRoles().retainAll(Set.of(UserRole.VIEWER));
        user.getRoles().add(UserRole.VIEWER);
        userRepository.save(user);
    }
}
