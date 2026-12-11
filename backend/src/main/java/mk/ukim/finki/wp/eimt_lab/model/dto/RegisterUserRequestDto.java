package mk.ukim.finki.wp.eimt_lab.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import mk.ukim.finki.wp.eimt_lab.model.domain.User;

public record RegisterUserRequestDto(
    @NotBlank @Size(max = 255) String name,
    @NotBlank @Size(max = 255) String surname,
    @NotBlank @Email @Size(max = 255) String email,
    @NotBlank @Size(max = 255) String username,
    @NotBlank String password
) {
    public User toUser() {
        return new User(name, surname, email, username, password);
    }
}
