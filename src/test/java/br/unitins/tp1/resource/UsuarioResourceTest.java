
package br.unitins.tp1.resource;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.unitins.tp1.service.UsuarioService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.jwt.build.Jwt;
import static io.restassured.RestAssured.given;

@QuarkusTest
class UsuarioResourceTest {

    @InjectMock
    UsuarioService service;

    @Test
    void deveListarUsuarios() {
        when(service.findAll()).thenReturn(List.of());

        given()
            .auth().oauth2(token("ADMINISTRADOR"))
            .when()
                .get("/usuarios")
            .then()
                .statusCode(200);

        verify(service).findAll();
    }

    @Test
    void deveExcluirUsuario() {
        given()
            .auth().oauth2(token("ADMINISTRADOR"))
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

    private static String token(String papel) {
        return Jwt.subject("1").groups(Set.of(papel)).sign();
    }
}
