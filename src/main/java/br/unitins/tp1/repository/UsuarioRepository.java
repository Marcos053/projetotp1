package br.unitins.tp1.repository;

import java.util.Optional;

import br.unitins.tp1.model.Usuario;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepository<Usuario> {

    public Optional<Usuario> findByEmail(String email) {
        return porEmail(email).singleResultOptional();
    }

    public Optional<Usuario> findByEmailComBloqueio(String email) {
        return porEmail(email).withLock(LockModeType.PESSIMISTIC_WRITE).singleResultOptional();
    }

    public Optional<Usuario> findByRecuperacaoSenhaComBloqueio(String hash) {
        return find("recuperacaoSenhaHash", hash)
                .withLock(LockModeType.PESSIMISTIC_WRITE)
                .singleResultOptional();
    }

    private PanacheQuery<Usuario> porEmail(String email) {
        return find("lower(email) = ?1", email);
    }
}
