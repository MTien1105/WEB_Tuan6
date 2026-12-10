package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Springboot19ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMapper userMapper;

    @Test
    void contextLoadsAndMapperWorks() {
        User user = userRepository.findByUsername("user01").orElseThrow();
        UserDTO dto = userMapper.toDTO(user);
        assertThat(dto.getUsername()).isEqualTo("user01");
        assertThat(dto.getEmail()).isEqualTo("user01@gmail.com");
        assertThat(dto.getFullName()).isEqualTo("Nguyễn Hữu Trung");
        assertThat(dto.getImages()).isEqualTo("/images/user.png");
        assertThat(dto.getRoleName()).isEqualTo("ROLE_USER");
    }

    @Test
    void loginWithUsernameAndEmailWorks() throws Exception {
        mockMvc.perform(formLogin("/login").user("user01").password("123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername("user01"));

        mockMvc.perform(formLogin("/login").user("user01@gmail.com").password("123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername("user01"));
    }

    @Test
    void homeDisplaysUserInfoInHeader() throws Exception {
        var session = mockMvc.perform(formLogin("/login").user("user01@gmail.com").password("123456"))
                .andReturn()
                .getRequest()
                .getSession();

        mockMvc.perform(get("/").session((org.springframework.mock.web.MockHttpSession) session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nguyễn Hữu Trung")))
                .andExpect(content().string(containsString("/images/user.png")))
                .andExpect(content().string(containsString("user01@gmail.com")));
    }
}
