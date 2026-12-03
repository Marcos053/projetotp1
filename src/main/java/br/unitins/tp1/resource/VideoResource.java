
package br.unitins.tp1.resource;

import java.net.URI;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.unitins.tp1.dto.VideoDTO;
import br.unitins.tp1.dto.VideoResponseDTO;
import br.unitins.tp1.service.VideoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/videos")
@RolesAllowed("ADMINISTRADOR")
@AuditarCrud
@Tag(name = "Vídeos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VideoResource {

    @Inject
    VideoService service;

    @GET
    public Response listar() {
        return Response.ok(
                service.findAll()
                        .stream()
                        .map(VideoResponseDTO::fromEntity)
                        .toList()
        ).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(
                VideoResponseDTO.fromEntity(service.findById(id))
        ).build();
    }

    @POST
    public Response inserir(@Valid VideoDTO dto) {
        var video = service.create(dto);

        return Response
                .created(URI.create("/videos/" + video.getId()))
                .entity(VideoResponseDTO.fromEntity(video))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(
            @PathParam("id") Long id,
            @Valid VideoDTO dto) {

        return Response.ok(
                VideoResponseDTO.fromEntity(service.update(id, dto))
        ).build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        service.delete(id);
        return Response.noContent().build();
    }
}
