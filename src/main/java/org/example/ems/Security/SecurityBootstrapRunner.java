package org.example.ems.Security;

import org.example.ems.Entity.UserAccount;
import org.example.ems.Entity.UserRole;
import org.example.ems.Repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "security.bootstrap.enabled", havingValue = "true", matchIfMissing = true)
public class SecurityBootstrapRunner implements ApplicationRunner {
    private final UserAccountRepository users;
    private final PasswordEncoder passwords;
    private final PasswordPolicy policy;
    private final String email;
    private final String password;
    public SecurityBootstrapRunner(UserAccountRepository users, PasswordEncoder passwords, PasswordPolicy policy,
                                  @Value("${security.bootstrap.admin-email:${SECURITY_BOOTSTRAP_ADMIN_EMAIL:}}") String email,
                                  @Value("${security.bootstrap.admin-password:${SECURITY_BOOTSTRAP_ADMIN_PASSWORD:}}") String password) {
        this.users = users; this.passwords = passwords; this.policy = policy; this.email = email; this.password = password;
    }
    @Override @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() > 0) return;
        if (email == null || email.isBlank() || password == null || password.isBlank())
            throw new IllegalStateException("No Orgnexa users exist. Set SECURITY_BOOTSTRAP_ADMIN_EMAIL and SECURITY_BOOTSTRAP_ADMIN_PASSWORD for the first startup.");
        policy.validate(password);
        UserAccount admin = new UserAccount(); admin.setEmail(email); admin.setPasswordHash(passwords.encode(password));
        admin.setRole(UserRole.HR_ADMIN); admin.setEnabled(true); admin.setAccountLocked(false);
        users.save(admin);
    }
}
