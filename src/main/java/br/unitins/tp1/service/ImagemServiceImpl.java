
package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.ImagemDTO;
import br.unitins.tp1.model.Anuncio;
import br.unitins.tp1.model.Imagem;
import br.unitins.tp1.repository.ImagemRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ImagemServiceImpl implements ImagemService {

    @Inject
    ImagemRepository repository;

    @Inject
    EntityManager em;

    @Override
    public List<Imagem> findAll() {
        return repository.listAll();
    }

    @Override
    public Imagem findById(Long id) {
        Imagem imagem = repository.findById(id);

        if (imagem == null) {
            throw new NotFoundException("Imagem não encontrada.");
        }

        return imagem;
    }

    @Override
    @Transactional
    public Imagem create(ImagemDTO dto) {
        Anuncio anuncio = em.find(Anuncio.class, dto.anuncioId());

        if (anuncio == null) {
            throw new NotFoundException("Anúncio não encontrado.");
        }

        Imagem imagem = new Imagem();
        imagem.setDescricao(dto.descricao());
        imagem.setUrl(dto.url());
        imagem.setAnuncio(anuncio);

        anuncio.getPublicidades().add(imagem);
        repository.persist(imagem);

        return imagem;
    }

    @Override
    @Transactional
    public Imagem update(Long id, ImagemDTO dto) {
        Imagem imagem = findById(id);
        Anuncio anuncio = em.find(Anuncio.class, dto.anuncioId());

        if (anuncio == null) {
            throw new NotFoundException("Anúncio não encontrado.");
        }

        if (imagem.getAnuncio() != anuncio) {
            imagem.getAnuncio().getPublicidades().remove(imagem);
            anuncio.getPublicidades().add(imagem);
        }

        imagem.setDescricao(dto.descricao());
        imagem.setUrl(dto.url());
        imagem.setAnuncio(anuncio);

        return imagem;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Imagem imagem = findById(id);

        imagem.getAnuncio().getPublicidades().remove(imagem);
        repository.delete(imagem);
    }
}