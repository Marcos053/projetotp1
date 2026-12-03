package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EditarPerfilDTO(
        @NotBlank @Size(max = 200) String nome,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 40) String apelido,
        @Pattern(regexp = "\\+?[0-9]{8,15}") String telefone,
        Boolean vendedor) {
}
