
package br.unitins.tp1.resource;

import static br.unitins.tp1.resource.CrudTestRequests.comoAdministrador;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.service.RedeSocialService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.ws.rs.NotFoundException;

@QuarkusTest
class RedeSocialResourceTest {

    @InjectMock
    RedeSocialService service;

    @Test
    void deveListarRedesSociais() {
        when(service.findAll()).thenReturn(List.of());

        comoAdministrador()
            .when().get("/redes-sociais")
            .then().statusCode(200);

        verify(service).findAll();
    }

    @Test
    void deveRetornarErroAoBuscarRedeSocialInexistente() {
        when(service.findById(1L)).thenThrow(new NotFoundException());

        comoAdministrador()
            .when().get("/redes-sociais/1")
            .then().statusCode(404);
    }

    @Test
    void deveExcluirRedeSocial() {
        comoAdministrador()
            .when().delete("/redes-sociais/1")
            .then().statusCode(204);

        verify(service).delete(1L);
    }
}
