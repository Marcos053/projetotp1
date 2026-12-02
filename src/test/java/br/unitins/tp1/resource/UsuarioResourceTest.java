
package br.unitins.tp1.resource;

import static br.unitins.tp1.resource.CrudTestRequests.comoAdministrador;
import static br.unitins.tp1.resource.CrudTestRequests.token;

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

        comoAdministrador()
            .when()
                .get("/usuarios")
            .then()
                .statusCode(200);

        verify(service).findAll();
    }

    @Test
    void deveExcluirUsuario() {
        comoAdministrador()
            .when()
                .delete("/usuarios/1")
            .then()
                .statusCode(204);

        verify(service).delete(1L);
    }

    @Test
    void bloqueiaCrudDeUsuarioSemToken() {
        given().get("/usuarios").then().statusCode(401);
    }

    @Test
    void bloqueiaCrudDeUsuarioParaComprador() {
        given().auth().oauth2(token("COMPRADOR")).get("/usuarios").then().statusCode(403);
    }

}
