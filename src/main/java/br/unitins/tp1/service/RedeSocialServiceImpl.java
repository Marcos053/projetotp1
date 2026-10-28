package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.RedeSocialDTO;
import br.unitins.tp1.model.Anuncio;
import br.unitins.tp1.model.RedeSocial;
import br.unitins.tp1.repository.RedeSocialRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class RedeSocialServiceImpl implements RedeSocialService {


@Inject
RedeSocialRepository repository;

@Inject
EntityManager em;

@Override
public List<RedeSocial> findAll() {
    return repository.listAll();
}

@Override
public RedeSocial findById(Long id) {
    RedeSocial redeSocial = repository.findById(id);

    if (redeSocial == null) {
        throw new NotFoundException("Rede social não encontrada.");
    }

    return redeSocial;
}

@Override
@Transactional
public RedeSocial create(RedeSocialDTO dto) {
    Anuncio anuncio = em.find(Anuncio.class, dto.anuncioId());

    if (anuncio == null) {
        throw new NotFoundException("Anúncio não encontrado.");
    }

    RedeSocial redeSocial = new RedeSocial();
    redeSocial.setTag(dto.tag());
    redeSocial.setTipo(dto.tipo());
    redeSocial.setAnuncio(anuncio);

    anuncio.getRedesSociais().add(redeSocial);
    repository.persist(redeSocial);

    return redeSocial;
}

@Override
@Transactional
public RedeSocial update(Long id, RedeSocialDTO dto) {
    RedeSocial redeSocial = findById(id);
    Anuncio anuncio = em.find(Anuncio.class, dto.anuncioId());

    if (anuncio == null) {
        throw new NotFoundException("Anúncio não encontrado.");
    }

    Anuncio anuncioAntigo = redeSocial.getAnuncio();

    if (!anuncioAntigo.getId().equals(anuncio.getId())) {
        anuncioAntigo.getRedesSociais().remove(redeSocial);
        anuncio.getRedesSociais().add(redeSocial);
    }

    redeSocial.setTag(dto.tag());
    redeSocial.setTipo(dto.tipo());
    redeSocial.setAnuncio(anuncio);

    return redeSocial;
}

@Override
@Transactional
public void delete(Long id) {
    RedeSocial redeSocial = findById(id);

    redeSocial.getAnuncio().getRedesSociais().remove(redeSocial);
    repository.delete(redeSocial);
}


}
