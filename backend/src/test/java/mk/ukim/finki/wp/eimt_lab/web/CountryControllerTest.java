package mk.ukim.finki.wp.eimt_lab.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import mk.ukim.finki.wp.eimt_lab.model.dto.DisplayCountryDto;
import mk.ukim.finki.wp.eimt_lab.service.application.CountryApplicationService;
import mk.ukim.finki.wp.eimt_lab.service.domain.ActivityLogService;
import mk.ukim.finki.wp.eimt_lab.web.controller.CountryController;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@WebMvcTest(CountryController.class)
class CountryControllerTest extends ControllerTest {
    private static final String VALID = """
            {"name":"Macedonia","continent":"Europe"}
            """;

    @MockitoBean
    private CountryApplicationService applicationService;
    @MockitoBean
    private ActivityLogService activityLogService;

    @Test
    void createReturns201() throws Exception {
        when(applicationService.create(any())).thenReturn(new DisplayCountryDto(5L, "Macedonia", "Europe"));

        mockMvc.perform(post("/api/countries").with(admin()).contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated());
    }

    @Test
    void createWithoutTokenReturns401() throws Exception {
        mockMvc.perform(post("/api/countries").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateWithInvalidBodyReturns400() throws Exception {
        mockMvc.perform(put("/api/countries/5").with(admin()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteMissingReturns404() throws Exception {
        when(applicationService.deleteById(9L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/countries/9").with(admin())).andExpect(status().isNotFound());
    }
}
