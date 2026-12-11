package mk.ukim.finki.wp.eimt_lab.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import mk.ukim.finki.wp.eimt_lab.model.dto.RegisterUserResponseDto;
import mk.ukim.finki.wp.eimt_lab.model.enums.Role;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.IncorrectPasswordException;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.UsernameAlreadyExistsException;
import mk.ukim.finki.wp.eimt_lab.service.application.UserApplicationService;
import mk.ukim.finki.wp.eimt_lab.web.controller.UserController;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@WebMvcTest(UserController.class)
class UserControllerTest extends ControllerTest {
    private static final String REGISTRATION = """
            {"name":"A","surname":"B","email":"a@example.com","username":"ab","password":"secret"}
            """;

    @MockitoBean
    private UserApplicationService userApplicationService;

    @Test
    void registerReturns201() throws Exception {
        when(userApplicationService.register(any()))
                .thenReturn(Optional.of(new RegisterUserResponseDto("ab", "A", "B", "a@example.com", Role.ROLE_USER)));

        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content(REGISTRATION))
                .andExpect(status().isCreated());
    }

    @Test
    void registerWithTakenUsernameReturns409() throws Exception {
        when(userApplicationService.register(any())).thenThrow(new UsernameAlreadyExistsException("ab"));

        mockMvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content(REGISTRATION))
                .andExpect(status().isConflict());
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        when(userApplicationService.login(any())).thenThrow(new IncorrectPasswordException());

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ab\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid username or password."));
    }

    @Test
    void listRequiresAdmin() throws Exception {
        mockMvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/users").with(regularUser())).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users").with(admin())).andExpect(status().isOk());
    }

    @Test
    void currentUserIsReturnedForValidToken() throws Exception {
        mockMvc.perform(get("/api/users/me").with(regularUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user"));
    }
}
