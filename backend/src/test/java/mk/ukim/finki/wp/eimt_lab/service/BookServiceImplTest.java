package mk.ukim.finki.wp.eimt_lab.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import mk.ukim.finki.wp.eimt_lab.model.domain.Author;
import mk.ukim.finki.wp.eimt_lab.model.domain.Book;
import mk.ukim.finki.wp.eimt_lab.model.domain.BookCategory;
import mk.ukim.finki.wp.eimt_lab.model.domain.BookLending;
import mk.ukim.finki.wp.eimt_lab.model.domain.BookState;
import mk.ukim.finki.wp.eimt_lab.model.domain.Country;
import mk.ukim.finki.wp.eimt_lab.model.domain.User;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.InsufficientStockException;
import mk.ukim.finki.wp.eimt_lab.model.exceptions.LibraryUserNotFoundException;
import mk.ukim.finki.wp.eimt_lab.repository.BookLendingRepository;
import mk.ukim.finki.wp.eimt_lab.repository.BookRepository;
import mk.ukim.finki.wp.eimt_lab.repository.UserRepository;
import mk.ukim.finki.wp.eimt_lab.service.domain.impl.BookServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {
    @Mock
    private BookRepository bookRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BookLendingRepository bookLendingRepository;
    @InjectMocks
    private BookServiceImpl bookService;

    private Book book(int copies) {
        Author author = new Author("Petre", "Andreevski", new Country("Macedonia", "Europe"));
        return new Book("Pirej", BookCategory.NOVEL, BookState.GOOD, author, false, copies);
    }

    @Test
    void updateCopiesAllEditableFields() {
        Book existing = book(1);
        Book changes = book(5);
        changes.setName("New name");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(bookRepository.save(existing)).thenReturn(existing);

        Book updated = bookService.update(1L, changes).orElseThrow();

        assertThat(updated.getName()).isEqualTo("New name");
        assertThat(updated.getAvailableCopies()).isEqualTo(5);
    }

    @Test
    void rentDecreasesCopiesAndStoresLending() {
        Book book = book(2);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(userRepository.findById(7L)).thenReturn(Optional.of(new User("A", "B", "a@example.com")));

        bookService.rent(1L, 7L);

        assertThat(book.getAvailableCopies()).isEqualTo(1);
        verify(bookLendingRepository).save(any(BookLending.class));
    }

    @Test
    void rentFailsWithoutAvailableCopies() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book(0)));

        assertThatThrownBy(() -> bookService.rent(1L, 7L)).isInstanceOf(InsufficientStockException.class);
        verify(bookLendingRepository, never()).save(any());
    }

    @Test
    void rentFailsForUnknownUser() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book(1)));
        when(userRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.rent(1L, 7L)).isInstanceOf(LibraryUserNotFoundException.class);
    }
}
