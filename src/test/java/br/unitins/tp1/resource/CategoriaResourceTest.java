
package br.unitins.tp1.resource;

import java.util.List;

import static br.unitins.tp1.resource.CrudTestRequests.token;
import static io.restassured.RestAssured.given;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.unitins.tp1.service.CategoriaService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import static br.unitins.tp1.resource.CrudTestRequests.comoAdministrador;

@QuarkusTest
class CategoriaResourceTest {

    @InjectMock
    CategoriaService service;

    @ParameterizedTest
    @ValueSource(strings = {"ADMINISTRADOR", "VENDEDOR"})
    void deveListarCategorias(String papel) {
        when(service.findAll()).thenReturn(List.of());

        given().auth().oauth2(token(papel))
            .when()
                .get("/categorias")
            .then()
                .statusCode(200);

        verify(service).findAll();
    }

    @Test
    void deveExcluirCategoria() {
        comoAdministrador()
            .when()
                .delete("/categorias/1")
            .then()
                .statusCode(204);

        verify(service).delete(1L);
    }
}
