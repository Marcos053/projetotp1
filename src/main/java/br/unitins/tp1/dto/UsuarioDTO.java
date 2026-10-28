package br.unitins.tp1.dto;

import java.util.Set;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UsuarioDTO(

        @NotBlank(message = "O nome deve ser informado.")
        String nome,

        @NotBlank(message = "O email deve ser informado.")
        @Email(message = "O email deve ser válido.")
        String email,

        @NotBlank(message = "A senha deve ser informada.")
        String senha,

        @NotNull(message = "O status deve ser informado.")
        StatusUsuario status,

        @NotNull(message = "Os papéis devem ser informados.")
        Set<Perfil> papeis

) {
}