package br.unitins.tp1.dto;

import java.time.LocalDateTime;
import java.util.Set;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusUsuario;
import br.unitins.tp1.model.Usuario;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        StatusUsuario status,
        LocalDateTime dataCadastro,
        Set<Perfil> papeis
) {

    public static UsuarioResponseDTO fromEntity(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getStatus(),
                usuario.getDataCadastro(),
                usuario.getPapeis()
        );
    }
}