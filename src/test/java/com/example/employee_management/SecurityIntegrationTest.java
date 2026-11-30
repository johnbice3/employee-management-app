package com.example.employee_management;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

@AutoConfigureMockMvc 
@SpringBootTest 
@Transactional
public class SecurityIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private MockMvc mockMvc;

    @BeforeEach 
    void setUp(){
        Company testCompany = new Company("Integration Test Company");
        Company companyInfo = companyRepository.save(testCompany);
        String encodedPassword = passwordEncoder.encode("testPassword123");

        User testUser = new User(companyInfo, "integratedTestUser", encodedPassword, "testUser@test.com");
        userRepository.save(testUser);
    }

    @Test 
    void shouldRejectUnauthorizedRequest() throws Exception {
        mockMvc.perform(get("/employees"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldApproveAuthorizedRequest() throws Exception {
        mockMvc.perform(
            get("/employees")
                .with(httpBasic("integratedTestUser", "testPassword123"))
        ).andExpect(status().isOk());
    }
}
