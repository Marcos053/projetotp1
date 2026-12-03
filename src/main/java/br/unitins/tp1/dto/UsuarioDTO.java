package br.unitins.tp1.dto;

import java.util.Set;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioDTO(

        @NotBlank(message = "O nome deve ser informado.")
        @Size(max = 200)
        String nome,

        @NotBlank(message = "O email deve ser informado.")
        @Email(message = "O email deve ser válido.")
        @Size(max = 254)
        String email,

        @NotBlank(message = "A senha deve ser informada.")
        @Size(min = 8, max = 72)
        String senha,

        @NotNull(message = "O status deve ser informado.")
        StatusUsuario status,

        @NotNull(message = "Os papéis devem ser informados.")
        Set<Perfil> papeis

) {
}
