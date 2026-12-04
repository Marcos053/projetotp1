package br.unitins.tp1.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiFunction;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.EntregaDigitalDTO;
import br.unitins.tp1.dto.EntregaDigitalResponseDTO;
import br.unitins.tp1.dto.PedidoResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Anuncio;
import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Pagamento;
import br.unitins.tp1.model.PagamentoBoleto;
import br.unitins.tp1.model.PagamentoCartaoCredito;
import br.unitins.tp1.model.PagamentoCartaoDebito;
import br.unitins.tp1.model.PagamentoPix;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusAnuncio;
import br.unitins.tp1.model.StatusPagamento;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.model.StatusUsuario;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.AnuncioRepository;
import br.unitins.tp1.repository.PedidoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class PedidoService {

    private static final BigDecimal VALOR_MAXIMO = new BigDecimal("9999999999.99");

    @Inject
    UsuarioService usuarios;

    @Inject
    AnuncioRepository anuncios;

    @Inject
    PedidoRepository pedidos;

    @Inject
    EntityManager entityManager;

    @Transactional
    public List<PedidoResponseDTO> comprar(Long usuarioId, String chave, CompraDTO dto) {
        Usuario comprador = buscarComprador(usuarioId);
        var criarPagamento = selecionarPagamento(dto.metodoPagamento());
        Map<Long, Long> quantidades = new TreeMap<>();
        dto.itens().forEach(item -> quantidades.merge(item.anuncioId(), item.quantidade().longValue(), Long::sum));

        if (chave != null) {
            entityManager.lock(comprador, LockModeType.PESSIMISTIC_WRITE);
            List<Pedido> anteriores = pedidos.findByChaveCompra(usuarioId, chave);
            if (!anteriores.isEmpty()) {
                verificarMesmaCompra(anteriores, dto.metodoPagamento(), quantidades);
                return anteriores.stream().map(PedidoResponseDTO::fromEntity).toList();
            }
        }

        LocalDateTime agora = LocalDateTime.now();
        Map<Long, Pedido> porVendedor = new LinkedHashMap<>();
        // A ordem dos IDs evita inverter a ordem de bloqueio de ofertas entre carrinhos.
        for (var entrada : quantidades.entrySet()) {
            if (entrada.getValue() > Integer.MAX_VALUE) {
                throw new BadRequestException("A quantidade do item excede o limite do pedido.");
            }
            Anuncio anuncio = buscarOfertaDisponivel(entrada.getKey());
            Usuario vendedor = anuncio.getVendedor();
            Pedido pedido = porVendedor.computeIfAbsent(vendedor.getId(),
                    id -> iniciarPedido(comprador, vendedor, agora));
            adicionarItem(pedido, anuncio, entrada.getValue().intValue());
        }

        for (Pedido pedido : porVendedor.values()) {
            Pagamento pagamento = criarPagamento.apply(pedido.getValor(), agora);
            pedido.setPagamento(pagamento);
            pedido.setChaveCompra(chave);
            if (pagamento.getStatus() == StatusPagamento.APROVADO) {
                pedido.setStatus(StatusPedido.PAGO);
            }
            pedidos.persist(pedido);
        }

        return porVendedor.values().stream().map(PedidoResponseDTO::fromEntity).toList();
    }

    @Transactional
    public List<PedidoResponseDTO> historico(Long usuarioId) {
        buscarComprador(usuarioId);
        return pedidos.findByComprador(usuarioId).stream().map(PedidoResponseDTO::fromEntity).toList();
    }

    @Transactional
    public List<PedidoResponseDTO> vendas(Long usuarioId) {
        Usuario usuario = usuarios.buscarContaAtiva(usuarioId);
        if (!administrador(usuario) && !usuario.getPapeis().contains(Perfil.VENDEDOR)) {
            throw new ForbiddenException();
        }
        return pedidos.findByVendedor(usuarioId).stream().map(PedidoResponseDTO::fromEntity).toList();
    }

    @Transactional
    public PedidoResponseDTO consultar(Long usuarioId, Long id) {
        return PedidoResponseDTO.fromEntity(buscarParaParticipante(usuarioId, id));
    }

    @Transactional
    public PedidoResponseDTO confirmarPagamento(Long usuarioId, Long id) {
        exigirAdministrador(usuarioId);
        Pedido pedido = exigirPedido(pedidos.findByIdComBloqueio(id));
        if (pedido.getPagamento() == null || pedido.getStatus() == StatusPedido.CANCELADO) {
            throw conflito("O pedido não tem um pagamento que possa ser confirmado.");
        }
        if (pedido.getPagamento().getStatus() == StatusPagamento.PENDENTE) {
            aprovar(pedido, LocalDateTime.now());
        }
        return PedidoResponseDTO.fromEntity(pedido);
    }

    @Transactional
    public List<PedidoResponseDTO> pagamentosPendentes(Long usuarioId) {
        exigirAdministrador(usuarioId);
        return pedidos.findPendentesDePagamento().stream().map(PedidoResponseDTO::fromEntity).toList();
    }

    @Transactional
    public EntregaDigitalResponseDTO consultarEntrega(Long usuarioId, Long id) {
        return EntregaDigitalResponseDTO.fromEntity(buscarParaParticipante(usuarioId, id));
    }

    @Transactional
    public EntregaDigitalResponseDTO informarEntrega(Long usuarioId, Long id, EntregaDigitalDTO dto) {
        Usuario usuario = usuarios.buscarContaAtiva(usuarioId);
        Pedido pedido = exigirPedido(pedidos.findByIdComBloqueio(id));
        if (!administrador(usuario)
                && (!usuario.getPapeis().contains(Perfil.VENDEDOR) || !pertence(pedido.getVendedor(), usuarioId))) {
            throw new ForbiddenException();
        }
        if (pedido.getPagamento() == null || pedido.getPagamento().getStatus() != StatusPagamento.APROVADO
                || pedido.getStatus() == StatusPedido.CANCELADO) {
            throw conflito("A entrega digital exige um pagamento aprovado.");
        }
        if (pedido.getStatus() == StatusPedido.CONCLUIDO && !dto.concluida()) {
            throw conflito("A entrega deste pedido já foi concluída.");
        }
        pedido.setInstrucoesEntrega(dto.instrucoes().strip());
        pedido.setStatus(dto.concluida() ? StatusPedido.CONCLUIDO : StatusPedido.EM_ANDAMENTO);
        return EntregaDigitalResponseDTO.fromEntity(pedido);
    }

    private Pedido buscarParaParticipante(Long usuarioId, Long id) {
        Usuario usuario = usuarios.buscarContaAtiva(usuarioId);
        Pedido pedido = exigirPedido(pedidos.findById(id));
        if (!administrador(usuario) && !pertence(pedido.getComprador(), usuarioId)
                && !pertence(pedido.getVendedor(), usuarioId)) {
            throw new NotFoundException("Pedido não encontrado.");
        }
        return pedido;
    }

    private static Pedido exigirPedido(Pedido pedido) {
        if (pedido == null) {
            throw new NotFoundException("Pedido não encontrado.");
        }
        return pedido;
    }

    private Usuario buscarComprador(Long id) {
        Usuario usuario = usuarios.buscarContaAtiva(id);
        if (!administrador(usuario) && !usuario.getPapeis().contains(Perfil.COMPRADOR)) {
            throw new ForbiddenException();
        }
        return usuario;
    }

    private Anuncio buscarOfertaDisponivel(Long id) {
        Anuncio anuncio = anuncios.findById(id, LockModeType.PESSIMISTIC_READ);
        if (anuncio == null || anuncio.getStatus() != StatusAnuncio.ATIVO || anuncio.getVendedor() == null
                || anuncio.getVendedor().getStatus() != StatusUsuario.ATIVO) {
            throw new NotFoundException("Anúncio disponível não encontrado.");
        }
        return anuncio;
    }

    private static Pedido iniciarPedido(Usuario comprador, Usuario vendedor, LocalDateTime data) {
        Pedido pedido = new Pedido();
        pedido.setComprador(comprador);
        pedido.setVendedor(vendedor);
        pedido.setData(data);
        pedido.setStatus(StatusPedido.PENDENTE);
        pedido.setValor(BigDecimal.ZERO);
        return pedido;
    }

    private static void adicionarItem(Pedido pedido, Anuncio anuncio, int quantidade) {
        BigDecimal subtotal = anuncio.getPreco().multiply(BigDecimal.valueOf(quantidade));
        BigDecimal valor = pedido.getValor().add(subtotal);
        if (valor.compareTo(VALOR_MAXIMO) > 0) {
            throw new BadRequestException("O valor total excede o limite do pedido.");
        }
        ItemPedido item = new ItemPedido();
        item.setPedido(pedido);
        item.setAnuncio(anuncio);
        item.setNomeAnuncio(anuncio.getTitulo());
        item.setQuantidade(quantidade);
        item.setPrecoUnitario(anuncio.getPreco());
        pedido.getItens().add(item);
        pedido.setValor(valor);
    }

    private static void aprovar(Pedido pedido, LocalDateTime data) {
        pedido.getPagamento().aprovar(data);
        pedido.setStatus(StatusPedido.PAGO);
    }

    private static BiFunction<BigDecimal, LocalDateTime, Pagamento> selecionarPagamento(String metodo) {
        return switch (metodo) {
            case PagamentoPix.METODO -> PagamentoPix::new;
            case PagamentoBoleto.METODO -> PagamentoBoleto::new;
            case PagamentoCartaoCredito.METODO -> PagamentoCartaoCredito::new;
            case PagamentoCartaoDebito.METODO -> PagamentoCartaoDebito::new;
            default -> throw new BadRequestException("Forma de pagamento inválida.");
        };
    }

    private static void verificarMesmaCompra(List<Pedido> anteriores, String metodo, Map<Long, Long> itens) {
        Map<Long, Long> itensAnteriores = new HashMap<>();
        for (Pedido pedido : anteriores) {
            if (!pedido.getPagamento().getMetodo().equals(metodo)) {
                throw conflito("A chave já foi usada para outra compra.");
            }
            for (ItemPedido item : pedido.getItens()) {
                itensAnteriores.put(item.getAnuncio().getId(), (long) item.getQuantidade());
            }
        }
        if (!itensAnteriores.equals(itens)) {
            throw conflito("A chave já foi usada para outra compra.");
        }
    }

    private void exigirAdministrador(Long usuarioId) {
        if (!administrador(usuarios.buscarContaAtiva(usuarioId))) {
            throw new ForbiddenException();
        }
    }

    private static boolean pertence(Usuario usuario, Long id) {
        return usuario != null && id.equals(usuario.getId());
    }

    private static boolean administrador(Usuario usuario) {
        return usuario.getPapeis().contains(Perfil.ADMINISTRADOR);
    }

    private static BusinessValidationException conflito(String detalhe) {
        return new BusinessValidationException(Response.Status.CONFLICT, detalhe, List.of());
    }
}
