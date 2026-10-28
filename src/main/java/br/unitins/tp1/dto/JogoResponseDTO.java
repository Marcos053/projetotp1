package br.unitins.tp1.dto;

import br.unitins.tp1.model.Jogo;

public record JogoResponseDTO(
        Long id,
        String nome,
        String genero,
        String plataforma
) {

    public static JogoResponseDTO fromEntity(Jogo jogo) {
        return new JogoResponseDTO(
                jogo.getId(),
                jogo.getNome(),
                jogo.getGenero(),
                jogo.getPlataforma()
        );
    }
}