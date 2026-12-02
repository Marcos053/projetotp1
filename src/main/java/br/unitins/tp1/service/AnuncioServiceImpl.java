
package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.AnuncioDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Anuncio;
import br.unitins.tp1.model.AnuncioProdutoDigital;
import br.unitins.tp1.model.AnuncioServico;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.model.Jogo;
import br.unitins.tp1.model.StatusAnuncio;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.AnuncioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class AnuncioServiceImpl implements AnuncioService {

    @Inject
    AnuncioRepository repository;

    @Inject
    EntityManager entityManager;

    @Override
    public List<Anuncio> findAll(String titulo, StatusAnuncio status,
            Long jogoId, Long categoriaId) {
        return repository.findByFiltros(titulo, status, jogoId, categoriaId);
    }

    @Override
    public Anuncio findById(Long id) {
        Anuncio anuncio = repository.findById(id);

        if (anuncio == null) {
            throw new NotFoundException("Anúncio não encontrado.");
        }

        return anuncio;
    }

    @Override
    public Anuncio findAtivoById(Long id) {
        Anuncio anuncio = findById(id);
        if (anuncio.getStatus() != StatusAnuncio.ATIVO) {
            throw new NotFoundException("Anúncio não encontrado.");
        }
        return anuncio;
    }

    @Override
    @Transactional
    public Anuncio create(AnuncioDTO dto) {
        validarTipo(dto);

        Anuncio anuncio = criarPorTipo(dto);
        preencher(anuncio, dto);

        repository.persist(anuncio);
        return anuncio;
    }

    @Override
    @Transactional
    public Anuncio update(Long id, AnuncioDTO dto) {
        validarTipo(dto);

        Anuncio atual = findById(id);

        if (!mesmoTipo(atual, dto)) {
            throw new BusinessValidationException(
             Response.Status.BAD_REQUEST,
             "Não é permitido alterar o tipo do anúncio durante a atualização.",
              List.of()
    );
}
        preencher(atual, dto);
        return atual;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Anuncio anuncio = findById(id);
        repository.delete(anuncio);
    }

    private Anuncio criarPorTipo(AnuncioDTO dto) {
        if (dto.tipo() == AnuncioDTO.TipoAnuncio.SERVICO) {
            return new AnuncioServico();
        }

        return new AnuncioProdutoDigital();
    }

    private boolean mesmoTipo(Anuncio anuncio, AnuncioDTO dto) {
        return (anuncio instanceof AnuncioServico
                    && dto.tipo() == AnuncioDTO.TipoAnuncio.SERVICO)
                || (anuncio instanceof AnuncioProdutoDigital
                    && dto.tipo() == AnuncioDTO.TipoAnuncio.PRODUTO_DIGITAL);
    }

    private void preencher(Anuncio anuncio, AnuncioDTO dto) {
        Usuario vendedor = buscarUsuario(dto.vendedorId());
        Jogo jogo = buscarJogo(dto.jogoId());
        Categoria categoria = buscarCategoria(dto.categoriaId());

        anuncio.setTitulo(dto.titulo());
        anuncio.setDescricao(dto.descricao());
        anuncio.setPrazoDuracao(dto.prazoDuracao());
        anuncio.setPreco(dto.preco());
        anuncio.setStatus(dto.status());
        anuncio.setVendedor(vendedor);
        anuncio.setJogo(jogo);
        anuncio.setCategoria(categoria);

        if (anuncio instanceof AnuncioServico servico) {
            if (dto.prazoExecucao() == null
                    || dto.prazoExecucao() <= 0
                    || dto.tipoServico() == null) {
                throw new BadRequestException(
                    "Serviço deve informar prazoExecucao e tipoServico.");
            }

            servico.setPrazoExecucao(dto.prazoExecucao());
            servico.setTipoServico(dto.tipoServico());
        }

        if (anuncio instanceof AnuncioProdutoDigital produto) {
            if (dto.tipoProduto() == null
                    || dto.formaEntrega() == null
                    || dto.formaEntrega().isBlank()) {
                throw new BadRequestException(
                    "Produto digital deve informar tipoProduto e formaEntrega.");
            }

            produto.setTipoProduto(dto.tipoProduto());
            produto.setFormaEntrega(dto.formaEntrega());
        }
    }

    private void validarTipo(AnuncioDTO dto) {
        if (dto.tipo() == null) {
            throw new BadRequestException(
                "O tipo do anúncio é obrigatório.");
        }
    }

    private Usuario buscarUsuario(Long id) {
        Usuario usuario = entityManager.find(Usuario.class, id);

        if (usuario == null) {
            throw new NotFoundException("Vendedor não encontrado.");
        }

        return usuario;
    }

    private Jogo buscarJogo(Long id) {
        Jogo jogo = entityManager.find(Jogo.class, id);

        if (jogo == null) {
            throw new NotFoundException("Jogo não encontrado.");
        }

        return jogo;
    }

    private Categoria buscarCategoria(Long id) {
        Categoria categoria = entityManager.find(Categoria.class, id);

        if (categoria == null) {
            throw new NotFoundException("Categoria não encontrada.");
        }

        return categoria;
    }

    @Override
    public List<Anuncio> findByTitulo(String titulo) {
        return repository.findByTitulo(titulo);
    }
}
