package mk.ukim.finki.wp.eimt_lab.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import mk.ukim.finki.wp.eimt_lab.model.domain.Author;
import mk.ukim.finki.wp.eimt_lab.model.domain.Book;
import mk.ukim.finki.wp.eimt_lab.model.domain.BookCategory;
import mk.ukim.finki.wp.eimt_lab.model.domain.BookState;

public record CreateBookDto(
        @NotBlank @Size(max = 255) String name,
        @NotNull BookCategory category,
        @NotNull BookState state,
        @NotNull Long authorId,
        boolean rented,
        @NotNull @Min(0) Integer availableCopies
) {
    public Book toBook(Author author){
        return new Book(name,category,state,author,rented,availableCopies);
    }
}
