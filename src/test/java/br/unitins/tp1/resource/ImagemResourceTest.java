
package br.unitins.tp1.resource;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.unitins.tp1.service.ImagemService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import static br.unitins.tp1.resource.CrudTestRequests.comoAdministrador;

@QuarkusTest
class ImagemResourceTest {

    @InjectMock
    ImagemService service;

    @Test
    void deveListarImagens() {
        when(service.findAll()).thenReturn(List.of());

        comoAdministrador()
            .when()
                .get("/imagens")
            .then()
                .statusCode(200);

        verify(service).findAll();
    }

    @Test
    void deveExcluirImagem() {
        comoAdministrador()
            .when()
                .delete("/imagens/1")
            .then()
                .statusCode(204);

        verify(service).delete(1L);
    }
}
