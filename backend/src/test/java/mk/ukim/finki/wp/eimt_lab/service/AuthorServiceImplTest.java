package mk.ukim.finki.wp.eimt_lab.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import mk.ukim.finki.wp.eimt_lab.model.domain.Author;
import mk.ukim.finki.wp.eimt_lab.model.domain.Country;
import mk.ukim.finki.wp.eimt_lab.repository.AuthorRepository;
import mk.ukim.finki.wp.eimt_lab.service.domain.impl.AuthorServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthorServiceImplTest {
    @Mock
    private AuthorRepository authorRepository;
    @InjectMocks
    private AuthorServiceImpl authorService;

    @Test
    void updateChangesExistingAuthor() {
        Author existing = new Author("Old", "Name", new Country("USA", "America"));
        Country country = new Country("Macedonia", "Europe");
        when(authorRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(authorRepository.save(existing)).thenReturn(existing);

        Author updated = authorService.update(1L, new Author("Petre", "Andreevski", country)).orElseThrow();

        assertThat(updated).isSameAs(existing);
        assertThat(updated.getSurname()).isEqualTo("Andreevski");
        assertThat(updated.getCountry()).isSameAs(country);
    }

    @Test
    void deleteDoesNothingForUnknownAuthor() {
        when(authorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThat(authorService.deleteById(1L)).isEmpty();
        verify(authorRepository, never()).delete(any());
    }
}
