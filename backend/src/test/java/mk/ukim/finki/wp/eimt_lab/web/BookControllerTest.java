package mk.ukim.finki.wp.eimt_lab.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import mk.ukim.finki.wp.eimt_lab.model.domain.BookCategory;
import mk.ukim.finki.wp.eimt_lab.model.domain.BookState;
import mk.ukim.finki.wp.eimt_lab.model.dto.DisplayBookDto;
import mk.ukim.finki.wp.eimt_lab.service.application.BookApplicationService;
import mk.ukim.finki.wp.eimt_lab.service.domain.ActivityLogService;
import mk.ukim.finki.wp.eimt_lab.web.controller.BookController;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@WebMvcTest(BookController.class)
class BookControllerTest extends ControllerTest {
    private static final String VALID = """
            {"name":"Pirej","category":"NOVEL","state":"GOOD","authorId":1,"rented":false,"availableCopies":2}
            """;

    @MockitoBean
    private BookApplicationService bookApplicationService;
    @MockitoBean
    private ActivityLogService activityLogService;

    private final DisplayBookDto book =
            new DisplayBookDto(5L, "Pirej", BookCategory.NOVEL, BookState.GOOD, 1L, false, 2);

    @Test
    void listIsPublic() throws Exception {
        mockMvc.perform(get("/api/books")).andExpect(status().isOk());
    }

    @Test
    void createReturns201WithLocation() throws Exception {
        when(bookApplicationService.create(any())).thenReturn(book);

        mockMvc.perform(post("/api/books").with(admin()).contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/books/5"));
    }

    @Test
    void createWithoutTokenReturns401() throws Exception {
        mockMvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(bookApplicationService);
    }

    @Test
    void createAsRegularUserReturns403() throws Exception {
        mockMvc.perform(post("/api/books").with(regularUser()).contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isForbidden());
        verifyNoInteractions(bookApplicationService);
    }

    @Test
    void invalidTokenReturns401() throws Exception {
        mockMvc.perform(delete("/api/books/5").header("Authorization", "Bearer not-a-token"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(bookApplicationService);
    }

    @Test
    void createWithInvalidBodyReturnsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/books").with(admin()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.authorId").exists());
    }

    @Test
    void updateWithInvalidBodyReturns400() throws Exception {
        mockMvc.perform(put("/api/books/5").with(admin()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingBookReturns404() throws Exception {
        when(bookApplicationService.findById(9L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/books/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("A book with id 9 does not exist."));
    }

    @Test
    void deleteReturns204() throws Exception {
        when(bookApplicationService.deleteById(5L)).thenReturn(Optional.of(book));

        mockMvc.perform(delete("/api/books/5").with(admin())).andExpect(status().isNoContent());
    }

    @Test
    void activityLogsRequireAdmin() throws Exception {
        mockMvc.perform(get("/api/books/logs")).andExpect(status().isUnauthorized());
    }
}
