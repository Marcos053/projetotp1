package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.unitins.tp1.dto.AnuncioDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.AnuncioServico;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.model.Jogo;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusAnuncio;
import br.unitins.tp1.model.StatusUsuario;
import br.unitins.tp1.model.TipoServico;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.AnuncioRepository;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;

@ExtendWith(MockitoExtension.class)
class AnuncioServiceImplTest {

    @Mock
    AnuncioRepository repository;

    @Mock
    EntityManager entityManager;

    @InjectMocks
    AnuncioServiceImpl service;

    @Test
    void vendedorPublicaEmSeuNomeEEntraNaVitrineComoAtivo() {
        Usuario vendedor = simularUsuario(10L, Perfil.VENDEDOR);
        simularJogoECategoria();

        var anuncio = service.create(10L, servico());

        assertSame(vendedor, anuncio.getVendedor());
        assertEquals(StatusAnuncio.ATIVO, anuncio.getStatus());
        verify(repository).persist(anuncio);
    }

    @Test
    void administradorGanhaPapelDeVendedorAoPublicarEConservaOsAnteriores() {
        Usuario admin = simularUsuario(10L, Perfil.ADMINISTRADOR, Perfil.COMPRADOR);
        simularJogoECategoria();

        var anuncio = service.create(10L, servico());

        assertSame(admin, anuncio.getVendedor());
        assertEquals(Set.of(Perfil.ADMINISTRADOR, Perfil.COMPRADOR, Perfil.VENDEDOR), admin.getPapeis());
    }

    @Test
    void vendedorConsultaApenasOsPropriosAnunciosNoGerenciamento() {
        simularUsuario(10L, Perfil.VENDEDOR);
        when(repository.findByFiltros("coach", null, null, null, 10L)).thenReturn(List.of());

        assertTrue(service.findGerenciaveis(10L, "coach", null, null, null).isEmpty());

        verify(repository).findByFiltros("coach", null, null, null, 10L);
    }

    @Test
    void vendedorNaoPodeGerenciarAnuncioAlheio() {
        simularUsuario(10L, Perfil.VENDEDOR);
        simularAnuncio(20L, StatusAnuncio.ATIVO);

        assertThrows(ForbiddenException.class, () -> service.findGerenciavel(10L, 42L));
        assertThrows(ForbiddenException.class, () -> service.update(10L, 42L, servico()));
        assertThrows(ForbiddenException.class, () -> service.desativar(10L, 42L));
        assertThrows(ForbiddenException.class, () -> service.delete(10L, 42L));
    }

    @Test
    void vendedorDesativaEExcluiOProprioAnuncio() {
        simularUsuario(10L, Perfil.VENDEDOR);
        var anuncio = simularAnuncio(10L, StatusAnuncio.ATIVO);

        service.desativar(10L, 42L);
        assertEquals(StatusAnuncio.INATIVO, anuncio.getStatus());
        assertThrows(NotFoundException.class, () -> service.findAtivoById(42L));

        service.delete(10L, 42L);
        assertEquals(StatusAnuncio.EXCLUIDO, anuncio.getStatus());
        assertThrows(NotFoundException.class, () -> service.findGerenciavel(10L, 42L));
    }

    @Test
    void vendedorNaoPodeDesfazerSuspensaoAoEditarAnuncio() {
        simularUsuario(10L, Perfil.VENDEDOR);
        var anuncio = simularAnuncio(10L, StatusAnuncio.SUSPENSO);
        simularJogoECategoria();

        assertThrows(ForbiddenException.class, () -> service.moderar(10L, 42L, StatusAnuncio.ATIVO));
        assertThrows(BusinessValidationException.class, () -> service.desativar(10L, 42L));
        service.update(10L, 42L, servico());

        assertEquals(StatusAnuncio.SUSPENSO, anuncio.getStatus());
        assertEquals("Coaching", anuncio.getTitulo());
    }

    private Usuario simularUsuario(Long id, Perfil... papeis) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setStatus(StatusUsuario.ATIVO);
        usuario.setPapeis(new HashSet<>(Set.of(papeis)));
        when(entityManager.find(Usuario.class, id)).thenReturn(usuario);
        return usuario;
    }

    private AnuncioServico simularAnuncio(Long vendedorId, StatusAnuncio status) {
        Usuario vendedor = new Usuario();
        vendedor.setId(vendedorId);
        AnuncioServico anuncio = new AnuncioServico();
        anuncio.setId(42L);
        anuncio.setVendedor(vendedor);
        anuncio.setStatus(status);
        when(repository.findById(42L)).thenReturn(anuncio);
        return anuncio;
    }

    private void simularJogoECategoria() {
        when(entityManager.find(Jogo.class, 1L)).thenReturn(new Jogo());
        when(entityManager.find(Categoria.class, 2L)).thenReturn(new Categoria());
    }

    private static AnuncioDTO servico() {
        return new AnuncioDTO("Coaching", new Date(0), "Sessão individual", new BigDecimal("40.00"),
                1L, 2L, AnuncioDTO.TipoAnuncio.SERVICO, 2, TipoServico.COACHING, null, null);
    }
}
