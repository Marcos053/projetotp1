
package br.unitins.tp1.resource;

import java.util.List;

import static br.unitins.tp1.resource.CrudTestRequests.token;
import static io.restassured.RestAssured.given;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.unitins.tp1.service.JogoService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import static br.unitins.tp1.resource.CrudTestRequests.comoAdministrador;

@QuarkusTest
class JogoResourceTest {

    @InjectMock
    JogoService service;

    @ParameterizedTest
    @ValueSource(strings = {"ADMINISTRADOR", "VENDEDOR"})
    void deveListarJogos(String papel) {
        when(service.findAll()).thenReturn(List.of());

        given().auth().oauth2(token(papel))
            .when()
                .get("/jogos")
            .then()
                .statusCode(200);

        verify(service).findAll();
    }

    @Test
    void deveExcluirJogo() {
        comoAdministrador()
            .when()
                .delete("/jogos/1")
            .then()
                .statusCode(204);

        verify(service).delete(1L);
    }
}
