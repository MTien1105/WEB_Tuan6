package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MSSQLServer",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class LoginIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMapper userMapper;

    @Test
    void loginPageLoads() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("IOTSTAR SHOP")))
                .andExpect(content().string(containsString("Đăng nhập")));
    }

    @Test
    void adminCanLoginAndSeeEmailInHeader() throws Exception {
        mockMvc.perform(formLogin("/login")
                        .userParameter("email")
                        .user("trungnh@hcmute.edu.vn")
                        .password("123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(authenticated().withUsername("trungnh@hcmute.edu.vn"));
    }

    @Test
    void mapStructMapsUserToDto() {
        User admin = userRepository.findByEmailWithRole("trungnh@hcmute.edu.vn").orElseThrow();
        UserDTO dto = userMapper.toDto(admin);

        assertThat(dto.getEmail()).isEqualTo("trungnh@hcmute.edu.vn");
        assertThat(dto.getRoleName()).isEqualTo("ADMIN");
        assertThat(dto.getRoleId()).isEqualTo(admin.getRole().getId());
    }
}
