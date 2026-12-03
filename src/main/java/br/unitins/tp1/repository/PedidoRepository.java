package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPagamento;
import br.unitins.tp1.model.StatusPedido;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PedidoRepository implements PanacheRepository<Pedido> {

    public Pedido findByIdComBloqueio(Long id) {
        // Bloqueia apenas o pedido, sem incluir as associações opcionais na consulta de bloqueio.
        Long bloqueado = (Long) getEntityManager()
                .createNativeQuery("select id from Pedido where id = :id for no key update", Long.class)
                .setParameter("id", id)
                .getSingleResultOrNull();
        return bloqueado == null ? null : findById(bloqueado);
    }

    public List<Pedido> findByComprador(Long compradorId) {
        return list("comprador.id = ?1 order by data desc, id desc", compradorId);
    }

    public List<Pedido> findByVendedor(Long vendedorId) {
        return list("vendedor.id = ?1 order by data desc, id desc", vendedorId);
    }

    public List<Pedido> findByChaveCompra(Long compradorId, String chave) {
        return list("comprador.id = ?1 and chaveCompra = ?2 order by id", compradorId, chave);
    }

    public List<Pedido> findPendentesDePagamento() {
        return list("status = ?1 and pagamento.status = ?2 order by data, id",
                StatusPedido.PENDENTE, StatusPagamento.PENDENTE);
    }
}
