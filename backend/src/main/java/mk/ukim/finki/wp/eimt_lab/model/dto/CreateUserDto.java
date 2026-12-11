package mk.ukim.finki.wp.eimt_lab.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import mk.ukim.finki.wp.eimt_lab.model.domain.Country;
import mk.ukim.finki.wp.eimt_lab.model.domain.User;



public record CreateUserDto(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 255) String surname,
        @NotBlank @Email @Size(max = 255) String email

) {
    public User toUser(){
        return new User(name,surname,email);
    }
}
