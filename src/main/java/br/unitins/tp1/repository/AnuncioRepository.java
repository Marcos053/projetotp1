package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Anuncio;
import br.unitins.tp1.model.StatusAnuncio;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AnuncioRepository implements PanacheRepository<Anuncio> {

    public List<Anuncio> findByFiltros(String titulo, StatusAnuncio status,
            Long jogoId, Long categoriaId) {

        StringBuilder query = new StringBuilder("1 = 1");
        java.util.List<Object> params = new java.util.ArrayList<>();

        if (titulo != null && !titulo.isBlank()) {
            query.append(" and lower(titulo) like ?").append(params.size() + 1);
            params.add("%" + titulo.toLowerCase() + "%");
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

        return find(query.toString(), params.toArray()).list();
    }

    public List<Anuncio> findByTitulo(String titulo) {
        
        return find("lower(titulo) like ?1", "%" + titulo.toLowerCase() + "%").list();

    }  
}
