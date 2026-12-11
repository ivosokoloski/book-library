package mk.ukim.finki.wp.eimt_lab.web;

import static org.mockito.Mockito.when;

import java.util.Optional;
import mk.ukim.finki.wp.eimt_lab.config.JwtWebSecurityConfig;
import mk.ukim.finki.wp.eimt_lab.constants.JwtConstants;
import mk.ukim.finki.wp.eimt_lab.helpers.JwtHelper;
import mk.ukim.finki.wp.eimt_lab.model.domain.User;
import mk.ukim.finki.wp.eimt_lab.model.enums.Role;
import mk.ukim.finki.wp.eimt_lab.service.domain.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@Import({JwtWebSecurityConfig.class, JwtHelper.class, JwtConstants.class})
@TestPropertySource(properties = "jwt.secret=dGVzdC1vbmx5LWtleS10ZXN0LW9ubHkta2V5LTEyMzQ=")
abstract class ControllerTest {
    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    private JwtHelper jwtHelper;
    @MockitoBean
    private UserService userService;

    protected RequestPostProcessor admin() {
        return authenticated("admin", Role.ROLE_ADMINISTRATOR);
    }

    protected RequestPostProcessor regularUser() {
        return authenticated("user", Role.ROLE_USER);
    }

    private RequestPostProcessor authenticated(String username, Role role) {
        User user = new User("Name", "Surname", username + "@example.com", username, "hash");
        user.setRole(role);
        when(userService.findByUsername(username)).thenReturn(Optional.of(user));
        String token = jwtHelper.generateToken(user);
        return request -> {
            request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
            return request;
        };
    }
}
