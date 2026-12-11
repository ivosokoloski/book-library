package mk.ukim.finki.wp.eimt_lab.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import mk.ukim.finki.wp.eimt_lab.model.domain.Author;
import mk.ukim.finki.wp.eimt_lab.model.domain.Country;

public record CreateCountryDto(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 255) String continent
) {
    public Country toCountry(){
        return new Country(name,continent);
    }
}
