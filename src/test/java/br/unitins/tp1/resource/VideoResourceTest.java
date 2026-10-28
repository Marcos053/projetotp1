
package br.unitins.tp1.resource;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.unitins.tp1.service.VideoService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import static io.restassured.RestAssured.given;

@QuarkusTest
class VideoResourceTest {

    @InjectMock
    VideoService service;

    @Test
    void deveListarVideos() {
        when(service.findAll()).thenReturn(List.of());

        given()
            .when()
                .get("/videos")
            .then()
                .statusCode(200);

        verify(service).findAll();
    }

    @Test
    void deveExcluirVideo() {
        given()
            .when()
                .delete("/videos/1")
            .then()
                .statusCode(204);

        verify(service).delete(1L);
    }
}
