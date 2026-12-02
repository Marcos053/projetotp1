package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.Anuncio;

public record AnuncioCatalogoResponseDTO(
        Long id,
        String titulo,
        String descricao,
        BigDecimal preco,
        String vendedorNome,
        Long jogoId,
        String jogoNome,
        Long categoriaId,
        String categoriaNome,
        AnuncioDTO.TipoAnuncio tipo,
        Integer prazoExecucao,
        String tipoServico,
        String tipoProduto,
        String formaEntrega) {

    public static AnuncioCatalogoResponseDTO fromEntity(Anuncio entidade) {
        AnuncioResponseDTO anuncio = AnuncioResponseDTO.fromEntity(entidade);
        return new AnuncioCatalogoResponseDTO(
                anuncio.id(),
                anuncio.titulo(),
                anuncio.descricao(),
                anuncio.preco(),
                anuncio.vendedorNome(),
                anuncio.jogoId(),
                anuncio.jogoNome(),
                anuncio.categoriaId(),
                anuncio.categoriaNome(),
                anuncio.tipo(),
                anuncio.prazoExecucao(),
                anuncio.tipoServico(),
                anuncio.tipoProduto(),
                anuncio.formaEntrega());
    }
}
