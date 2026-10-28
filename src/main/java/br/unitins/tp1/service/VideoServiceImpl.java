
package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.VideoDTO;
import br.unitins.tp1.model.Anuncio;
import br.unitins.tp1.model.Video;
import br.unitins.tp1.repository.VideoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class VideoServiceImpl implements VideoService {

    @Inject
    VideoRepository repository;

    @Inject
    EntityManager em;

    @Override
    public List<Video> findAll() {
        return repository.listAll();
    }

    @Override
    public Video findById(Long id) {
        Video video = repository.findById(id);

        if (video == null) {
            throw new NotFoundException("Vídeo não encontrado.");
        }

        return video;
    }

    @Override
    @Transactional
    public Video create(VideoDTO dto) {
        Anuncio anuncio = em.find(Anuncio.class, dto.anuncioId());

        if (anuncio == null) {
            throw new NotFoundException("Anúncio não encontrado.");
        }

        Video video = new Video();
        video.setDescricao(dto.descricao());
        video.setUrl(dto.url());
        video.setAnuncio(anuncio);

        anuncio.getPublicidades().add(video);
        repository.persist(video);

        return video;
    }

    @Override
    @Transactional
    public Video update(Long id, VideoDTO dto) {
        Video video = findById(id);
        Anuncio anuncio = em.find(Anuncio.class, dto.anuncioId());

        if (anuncio == null) {
            throw new NotFoundException("Anúncio não encontrado.");
        }

        if (video.getAnuncio() != anuncio) {
            video.getAnuncio().getPublicidades().remove(video);
            anuncio.getPublicidades().add(video);
        }

        video.setDescricao(dto.descricao());
        video.setUrl(dto.url());
        video.setAnuncio(anuncio);

        return video;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Video video = findById(id);

        video.getAnuncio().getPublicidades().remove(video);
        repository.delete(video);
    }
}