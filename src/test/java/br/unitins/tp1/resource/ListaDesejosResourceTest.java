
package br.unitins.tp1.resource;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.unitins.tp1.service.ListaDesejosService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import static io.restassured.RestAssured.given;

@QuarkusTest
class ListaDesejosResourceTest {

    @InjectMock
    ListaDesejosService service;

    @Test
    void deveListarListasDeDesejos() {
        when(service.findAll()).thenReturn(List.of());

        given()
            .when().get("/listas-desejos")
            .then().statusCode(200);

        verify(service).findAll();
    }

    @Test
    void deveExcluirListaDeDesejos() {
        given()
            .when().delete("/listas-desejos/1")
            .then().statusCode(204);

        verify(service).delete(1L);
    }
}
