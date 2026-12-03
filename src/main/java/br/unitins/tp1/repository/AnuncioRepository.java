package br.unitins.tp1.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.unitins.tp1.model.Anuncio;
import br.unitins.tp1.model.StatusAnuncio;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AnuncioRepository implements PanacheRepository<Anuncio> {

    public List<Anuncio> findByFiltros(String titulo, StatusAnuncio status,
            Long jogoId, Long categoriaId) {
        return findByFiltros(titulo, status, jogoId, categoriaId, null);
    }

    public List<Anuncio> findByFiltros(String titulo, StatusAnuncio status,
            Long jogoId, Long categoriaId, Long vendedorId) {
        StringBuilder query = new StringBuilder("status <> ?1");
        List<Object> params = new ArrayList<>();
        params.add(StatusAnuncio.EXCLUIDO);

        if (titulo != null && !titulo.isBlank()) {
            query.append(" and lower(titulo) like ?").append(params.size() + 1);
            params.add("%" + titulo.toLowerCase(Locale.ROOT) + "%");
        }

        if (status != null) {
            query.append(" and status = ?").append(params.size() + 1);
            params.add(status);
        }

        if (jogoId != null) {
            query.append(" and jogo.id = ?").append(params.size() + 1);
            params.add(jogoId);
        }

        if (categoriaId != null) {
            query.append(" and categoria.id = ?").append(params.size() + 1);
            params.add(categoriaId);
        }

        if (vendedorId != null) {
            query.append(" and vendedor.id = ?").append(params.size() + 1);
            params.add(vendedorId);
        }

        return find(query.toString(), params.toArray()).list();
    }
}
