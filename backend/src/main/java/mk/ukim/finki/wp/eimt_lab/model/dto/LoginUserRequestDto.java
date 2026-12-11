package mk.ukim.finki.wp.eimt_lab.model.dto;

import jakarta.validation.constraints.NotBlank;
public record LoginUserRequestDto(
    @NotBlank String username,
    @NotBlank String password
) {
}
