
package br.unitins.tp1.resource;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.unitins.tp1.service.UsuarioService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import static io.restassured.RestAssured.given;

@QuarkusTest
class UsuarioResourceTest {

    @InjectMock
    UsuarioService service;

    @Test
    void deveListarUsuarios() {
        when(service.findAll()).thenReturn(List.of());

        given()
            .when()
                .get("/usuarios")
            .then()
                .statusCode(200);

        verify(service).findAll();
    }

    @Test
    void deveExcluirUsuario() {
        given()
            .when()
                .delete("/usuarios/1")
            .then()
                .statusCode(204);

        verify(service).delete(1L);
    }
}
