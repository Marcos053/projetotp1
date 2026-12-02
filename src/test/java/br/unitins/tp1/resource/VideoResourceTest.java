
package br.unitins.tp1.resource;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.unitins.tp1.service.VideoService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import static br.unitins.tp1.resource.CrudTestRequests.comoAdministrador;

@QuarkusTest
class VideoResourceTest {

    @InjectMock
    VideoService service;

    @Test
    void deveListarVideos() {
        when(service.findAll()).thenReturn(List.of());

        comoAdministrador()
            .when()
                .get("/videos")
            .then()
                .statusCode(200);

        verify(service).findAll();
    }

    @Test
    void deveExcluirVideo() {
        comoAdministrador()
            .when()
                .delete("/videos/1")
            .then()
                .statusCode(204);

        verify(service).delete(1L);
    }
}
