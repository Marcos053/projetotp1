package br.unitins.tp1.repository;

import java.util.Optional;

import br.unitins.tp1.model.ListaDesejos;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ListaDesejosRepository implements PanacheRepository<ListaDesejos> {

    public Optional<ListaDesejos> findByUsuario(Long usuarioId) {
        return find("usuario.id", usuarioId).singleResultOptional();
    }
}
