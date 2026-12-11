package mk.ukim.finki.wp.eimt_lab.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import mk.ukim.finki.wp.eimt_lab.model.domain.*;

public record CreateAuthorDto(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 255) String surname,
        @NotNull Long countryId
) {
    public Author toAuthor(Country country){
        return new Author(name,surname,country);
    }
}
