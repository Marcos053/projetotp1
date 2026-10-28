
package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.service.RedeSocialService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class RedeSocialResourceTest {

    @InjectMock
    RedeSocialService service;

    @Test
    void deveListarRedesSociais() {
        when(service.findAll()).thenReturn(List.of());

        given()
            .when().get("/redes-sociais")
            .then().statusCode(200);

        verify(service).findAll();
    }

    @Test
    void deveBuscarRedeSocialPorId() {
        when(service.findById(1L)).thenReturn(null);

        given()
            .when().get("/redes-sociais/1")
            .then().statusCode(500);
    }

    @Test
    void deveExcluirRedeSocial() {
        given()
            .when().delete("/redes-sociais/1")
            .then().statusCode(204);

        verify(service).delete(1L);
    }
}
