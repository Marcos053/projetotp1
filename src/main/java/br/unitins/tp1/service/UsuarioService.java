package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.EditarPerfilDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.LoginResponseDTO;
import br.unitins.tp1.dto.PerfilResponseDTO;
import br.unitins.tp1.dto.UsuarioDTO;
import br.unitins.tp1.model.Usuario;

public interface UsuarioService {

    List<Usuario> findAll();

    Usuario findById(Long id);
    Usuario buscarContaAtiva(Long id);

    Usuario create(UsuarioDTO dto);

    Usuario update(Long id, UsuarioDTO dto);

    void delete(Long id);

    PerfilResponseDTO cadastrar(CadastroSimplesDTO dto);
    PerfilResponseDTO cadastrar(CadastroCompletoDTO dto);
    LoginResponseDTO autenticar(LoginDTO dto);
    PerfilResponseDTO consultarPerfil(Long id);
    PerfilResponseDTO editarPerfil(Long id, EditarPerfilDTO dto);
    void alterarSenha(Long id, AlterarSenhaDTO dto);
}
