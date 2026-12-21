package org.example.ems;

import org.example.ems.Entity.UserAccount;
import org.example.ems.Entity.UserRole;
import org.example.ems.Repository.RefreshTokenRepository;
import org.example.ems.Repository.UserAccountRepository;
import org.example.ems.Security.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityAuthorizationTest {
    @Autowired MockMvc mvc;
    @Autowired UserAccountRepository users;
    @Autowired RefreshTokenRepository refreshTokens;
    @Autowired PasswordEncoder passwords;
    @Autowired JwtTokenService jwt;
    private UserAccount employee;
    private UserAccount admin;

    @BeforeEach void setUp() {
        refreshTokens.deleteAll(); users.deleteAll();
        employee = user("person@example.com", UserRole.EMPLOYEE);
        admin = user("admin@example.com", UserRole.HR_ADMIN);
    }
    @Test void protectedEmployeeApiRejectsAnonymousCaller() throws Exception {
        mvc.perform(get("/api/findAll")).andExpect(status().isUnauthorized());
    }
    @Test void employeeRoleCannotOpenHrEmployeeApi() throws Exception {
        mvc.perform(get("/api/findAll").header("Authorization", "Bearer " + jwt.createAccessToken(employee)))
                .andExpect(status().isForbidden());
    }
    @Test void hrAdminCanAccessHrEmployeeApi() throws Exception {
        mvc.perform(get("/api/findAll").header("Authorization", "Bearer " + jwt.createAccessToken(admin)))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
    }
    @Test void loginReturnsAccessTokenAndHttpOnlyRefreshCookie() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@example.com\",\"password\":\"Strong!Pass9\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.user.role").value("HR_ADMIN"))
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("HttpOnly")));
    }
    private UserAccount user(String email, UserRole role) {
        UserAccount account = new UserAccount(); account.setEmail(email); account.setPasswordHash(passwords.encode("Strong!Pass9"));
        account.setRole(role); account.setEnabled(true); account.setAccountLocked(false); return users.saveAndFlush(account);
    }
}
