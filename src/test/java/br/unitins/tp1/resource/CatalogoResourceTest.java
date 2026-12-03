package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import br.unitins.tp1.model.AnuncioProdutoDigital;
import br.unitins.tp1.model.AnuncioServico;
import br.unitins.tp1.model.StatusAnuncio;
import br.unitins.tp1.model.TipoProdutoDigital;
import br.unitins.tp1.model.TipoServico;
import br.unitins.tp1.repository.AnuncioRepository;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class CatalogoResourceTest {

    @InjectMock
    AnuncioRepository repository;

    @Test
    void filtraAnunciosAtivosEConverteServicoParaDtoDoCatalogo() {
        var anuncio = new AnuncioServico();
        anuncio.setTitulo("Coaching de LoL");
        anuncio.setStatus(StatusAnuncio.ATIVO);
        anuncio.setTipoServico(TipoServico.COACHING);
        anuncio.setPrazoExecucao(2);
        when(repository.findByFiltros("LoL", StatusAnuncio.ATIVO, 3L, 7L))
                .thenReturn(List.of(anuncio));

        given()
                .queryParam("titulo", "LoL")
                .queryParam("jogoId", 3)
                .queryParam("categoriaId", 7)
                .queryParam("status", "SUSPENSO")
        .when()
                .get("/catalogo/anuncios")
        .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].titulo", is("Coaching de LoL"))
                .body("[0].tipo", is("SERVICO"))
                .body("[0].tipoServico", is("COACHING"))
                .body("[0].prazoExecucao", is(2))
                .body("[0]", not(hasKey("status")));
    }

    @Test
    void retornaDetalhesDoProdutoDigitalAtivo() {
        var anuncio = new AnuncioProdutoDigital();
        anuncio.setId(5L);
        anuncio.setStatus(StatusAnuncio.ATIVO);
        anuncio.setPreco(new BigDecimal("29.90"));
        anuncio.setTipoProduto(TipoProdutoDigital.CHAVE_JOGO);
        anuncio.setFormaEntrega("Código entregue digitalmente");
        when(repository.findById(5L)).thenReturn(anuncio);

        given()
        .when()
                .get("/catalogo/anuncios/5")
        .then()
                .statusCode(200)
                .body("id", is(5))
                .body("preco", is(29.90F))
                .body("tipo", is("PRODUTO_DIGITAL"))
                .body("tipoProduto", is("CHAVE_JOGO"))
                .body("formaEntrega", is("Código entregue digitalmente"))
                .body("$", not(hasKey("vendedorId")));
    }

    @ParameterizedTest
    @EnumSource(value = StatusAnuncio.class, names = {"INATIVO", "SUSPENSO", "EXCLUIDO"})
    void ocultaAnuncioIndisponivel(StatusAnuncio status) {
        var anuncio = new AnuncioProdutoDigital();
        anuncio.setStatus(status);
        when(repository.findById(5L)).thenReturn(anuncio);

        given()
        .when()
                .get("/catalogo/anuncios/5")
        .then()
                .statusCode(404);
    }

    @Test
    void retorna404ParaAnuncioInexistente() {
        given()
        .when()
                .get("/catalogo/anuncios/999")
        .then()
                .statusCode(404);
    }
}
