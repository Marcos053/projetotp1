package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.RedeSocialDTO;
import br.unitins.tp1.model.RedeSocial;

public interface RedeSocialService {


List<RedeSocial> findAll();

RedeSocial findById(Long id);

RedeSocial create(RedeSocialDTO dto);

RedeSocial update(Long id, RedeSocialDTO dto);

void delete(Long id);


}
