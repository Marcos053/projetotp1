
package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.VideoDTO;
import br.unitins.tp1.model.Video;

public interface VideoService {

    List<Video> findAll();

    Video findById(Long id);

    Video create(VideoDTO dto);

    Video update(Long id, VideoDTO dto);

    void delete(Long id);
}