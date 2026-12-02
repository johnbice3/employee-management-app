package com.example.employee_management;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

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
        String adminEncodedPassword = passwordEncoder.encode("adminPassword123");

        User testUser = new User(companyInfo, "integratedTestUser", encodedPassword, "testUser@test.com");
        userRepository.save(testUser);

        User testAdmin = new User(companyInfo, "integratedTestAdmin", adminEncodedPassword, "testAdmin@test.com", CompanyRole.COMPANY_ADMIN);
        userRepository.save(testAdmin);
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
    @Test
    void shouldRejectUnauthenticatedAdminRequest() throws Exception {
        mockMvc.perform(
            get("/admin/test"))
            .andExpect(status().isUnauthorized());
    }
    @Test
    void shouldRejectAdminAccessForBasicUser() throws Exception {
        mockMvc.perform(
            get("/admin/test")
                .with(httpBasic("integratedTestUser", "testPassword123"))
        ).andExpect(status().isForbidden());
    }
    @Test
    void shouldAllowAdminAccessForCompanyAdmin() throws Exception {
        mockMvc.perform(
            get("/admin/test")
                .with(httpBasic("integratedTestAdmin", "adminPassword123"))
        ).andExpect(status().isOk());
    }
}

@RestController 
class IntegratedTestingTempAdminController {

    @GetMapping("/admin/test")
    public String testAdminAccess(){
        return "Admin access granted";
    }
}
