package mk.ukim.finki.wp.eimt_lab.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import mk.ukim.finki.wp.eimt_lab.model.dto.DisplayAuthorDto;
import mk.ukim.finki.wp.eimt_lab.service.application.AuthorApplicationService;
import mk.ukim.finki.wp.eimt_lab.service.domain.ActivityLogService;
import mk.ukim.finki.wp.eimt_lab.web.controller.AuthorController;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@WebMvcTest(AuthorController.class)
class AuthorControllerTest extends ControllerTest {
    private static final String VALID = """
            {"name":"A","surname":"B","countryId":1}
            """;

    @MockitoBean
    private AuthorApplicationService applicationService;
    @MockitoBean
    private ActivityLogService activityLogService;

    @Test
    void createReturns201() throws Exception {
        when(applicationService.create(any())).thenReturn(new DisplayAuthorDto(5L, "A", "B", 1L));

        mockMvc.perform(post("/api/authors").with(admin()).contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated());
    }

    @Test
    void createWithoutTokenReturns401() throws Exception {
        mockMvc.perform(post("/api/authors").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateWithInvalidBodyReturns400() throws Exception {
        mockMvc.perform(put("/api/authors/5").with(admin()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteMissingReturns404() throws Exception {
        when(applicationService.deleteById(9L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/authors/9").with(admin())).andExpect(status().isNotFound());
    }
}
