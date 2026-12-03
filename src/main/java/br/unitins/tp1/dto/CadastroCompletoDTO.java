package br.unitins.tp1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroCompletoDTO(
        @NotBlank @Size(max = 200) String nome,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = 72) String senha,
        @NotBlank @Size(max = 40) String apelido,
        @NotBlank @Pattern(regexp = "\\+?[0-9]{8,15}") String telefone,
        Boolean vendedor) {
}
