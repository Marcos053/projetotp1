package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.Date;

import br.unitins.tp1.model.Anuncio;
import br.unitins.tp1.model.AnuncioProdutoDigital;
import br.unitins.tp1.model.AnuncioServico;
import br.unitins.tp1.model.StatusAnuncio;

public record AnuncioResponseDTO(
    Long id,
    String titulo,
    String descricao,
    BigDecimal preco,
    StatusAnuncio status,
    Long vendedorId,
    String vendedorNome,
    Long jogoId,
    String jogoNome,
    Long categoriaId,
    String categoriaNome,
    AnuncioDTO.TipoAnuncio tipo,
    Date prazoDuracao,
    Integer prazoExecucao,
    String tipoServico,
    String tipoProduto,
    String formaEntrega
) {

    public static AnuncioResponseDTO fromEntity(Anuncio anuncio) {
        Long vendedorId = null;
        String vendedorNome = null;

        if (anuncio.getVendedor() != null) {
            vendedorId = anuncio.getVendedor().getId();
            vendedorNome = anuncio.getVendedor().getNome();
        }

        Long jogoId = null;
        String jogoNome = null;

        if (anuncio.getJogo() != null) {
            jogoId = anuncio.getJogo().getId();
            jogoNome = anuncio.getJogo().getNome();
        }

        Long categoriaId = null;
        String categoriaNome = null;

        if (anuncio.getCategoria() != null) {
            categoriaId = anuncio.getCategoria().getId();
            categoriaNome = anuncio.getCategoria().getNome();
        }

        AnuncioDTO.TipoAnuncio tipo = null;
        Integer prazoExecucao = null;
        String tipoServico = null;
        String tipoProduto = null;
        String formaEntrega = null;

        if (anuncio instanceof AnuncioServico servico) {
            tipo = AnuncioDTO.TipoAnuncio.SERVICO;
            prazoExecucao = servico.getPrazoExecucao();

            if (servico.getTipoServico() != null) {
                tipoServico = servico.getTipoServico().name();
            }

        } else if (anuncio instanceof AnuncioProdutoDigital produto) {
            tipo = AnuncioDTO.TipoAnuncio.PRODUTO_DIGITAL;

            if (produto.getTipoProduto() != null) {
                tipoProduto = produto.getTipoProduto().name();
            }

            formaEntrega = produto.getFormaEntrega();
        }

        return new AnuncioResponseDTO(
            anuncio.getId(),
            anuncio.getTitulo(),
            anuncio.getDescricao(),
            anuncio.getPreco(),
            anuncio.getStatus(),
            vendedorId,
            vendedorNome,
            jogoId,
            jogoNome,
            categoriaId,
            categoriaNome,
            tipo,
            anuncio.getPrazoDuracao(),
            prazoExecucao,
            tipoServico,
            tipoProduto,
            formaEntrega
        );
    }
}