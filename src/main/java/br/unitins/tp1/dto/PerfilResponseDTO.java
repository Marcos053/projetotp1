package br.unitins.tp1.dto;

import java.util.Set;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;

public record PerfilResponseDTO(
        Long id, String nome, String email, String apelido, String telefone, Set<Perfil> papeis) {

    public static PerfilResponseDTO fromEntity(Usuario usuario) {
        return new PerfilResponseDTO(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getApelido(), usuario.getTelefone(), Set.copyOf(usuario.getPapeis()));
    }
}
