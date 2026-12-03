package br.unitins.tp1.resource;

import static br.unitins.tp1.resource.CrudTestRequests.comoAdministrador;
import static br.unitins.tp1.resource.CrudTestRequests.token;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import org.jboss.logmanager.ExtLogRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import br.unitins.tp1.dto.CategoriaDTO;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.service.CategoriaService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.ws.rs.NotFoundException;

@QuarkusTest
class CrudSegurancaTest {

    @InjectMock
    CategoriaService categorias;

    @ParameterizedTest
    @CsvSource({
        "/anuncios,400", "/categorias,403", "/imagens,403", "/jogos,403",
        "/listas-desejos,403", "/redes-sociais,403", "/usuarios,403", "/videos,403"
    })
    void crudAplicaOsPapeisConfigurados(String rota, int statusPostVendedor) {
        given().get(rota).then().statusCode(401);
        given().auth().oauth2(token("COMPRADOR")).get(rota).then().statusCode(403);
        given().auth().oauth2(token("VENDEDOR")).contentType(ContentType.JSON).body("{}")
                .post(rota).then().statusCode(statusPostVendedor);
    }

    @Test
    void rejeitaTokenInvalido() {
        given().auth().oauth2("token-invalido").get("/categorias").then().statusCode(401);
    }

    @Test
    void registraIdOperacaoUsuarioEStatusSemIncluirDadosDaRequisicao() {
        String dadoPrivado = "dado-que-nao-deve-ir-para-o-log";
        String jwt = token("ADMINISTRADOR");
        Categoria categoria = new Categoria();
        categoria.setId(42L);
        categoria.setNome(dadoPrivado);
        when(categorias.create(new CategoriaDTO(dadoPrivado))).thenReturn(categoria);
        when(categorias.findById(42L)).thenReturn(categoria);
        when(categorias.findById(99L)).thenThrow(new NotFoundException(dadoPrivado));
        when(categorias.update(42L, new CategoriaDTO(dadoPrivado))).thenReturn(categoria);

        var mensagens = new CopyOnWriteArrayList<String>();
        Logger log = Logger.getLogger(AuditoriaCrudFilter.class.getName());
        Handler handler = new Handler() {
            @Override
            public void publish(LogRecord record) {
                mensagens.add(record instanceof ExtLogRecord estendido
                        ? estendido.getFormattedMessage() : record.getMessage());
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };
        log.addHandler(handler);
        try {
            given().auth().oauth2(jwt).contentType(ContentType.JSON).body(Map.of("nome", dadoPrivado))
                    .post("/categorias").then().statusCode(201);
            comoAdministrador().queryParam("busca", dadoPrivado)
                    .get("/categorias/42").then().statusCode(200);
            comoAdministrador().contentType(ContentType.JSON).body(Map.of("nome", dadoPrivado))
                    .put("/categorias/42").then().statusCode(200);
            comoAdministrador().delete("/categorias/42").then().statusCode(204);
            comoAdministrador().get("/categorias/99").then().statusCode(404);
            given().get("/categorias").then().statusCode(401);
            given().auth().oauth2(token("COMPRADOR")).get("/categorias").then().statusCode(403);
        } finally {
            log.removeHandler(handler);
        }

        assertEquals(List.of(
                "crud recurso=/categorias operacao=inserir metodo=POST id=42 usuario=17 status=201",
                "crud recurso=/categorias operacao=buscarPorId metodo=GET id=42 usuario=17 status=200",
                "crud recurso=/categorias operacao=atualizar metodo=PUT id=42 usuario=17 status=200",
                "crud recurso=/categorias operacao=excluir metodo=DELETE id=42 usuario=17 status=204",
                "crud recurso=/categorias operacao=buscarPorId metodo=GET id=99 usuario=17 status=404",
                "crud recurso=/categorias operacao=listar metodo=GET id=- usuario=- status=401",
                "crud recurso=/categorias operacao=listar metodo=GET id=- usuario=17 status=403"),
                mensagens);
        assertFalse(mensagens.stream().anyMatch(mensagem -> mensagem.contains(dadoPrivado) || mensagem.contains(jwt)));
    }
}
