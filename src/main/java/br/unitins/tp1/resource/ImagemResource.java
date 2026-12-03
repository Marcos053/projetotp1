
package br.unitins.tp1.resource;

import java.net.URI;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.unitins.tp1.dto.ImagemDTO;
import br.unitins.tp1.dto.ImagemResponseDTO;
import br.unitins.tp1.service.ImagemService;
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

@Path("/imagens")
@RolesAllowed("ADMINISTRADOR")
@AuditarCrud
@Tag(name = "Imagens")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ImagemResource {

    @Inject
    ImagemService service;

    @GET
    public Response listar() {
        return Response.ok(
                service.findAll()
                        .stream()
                        .map(ImagemResponseDTO::fromEntity)
                        .toList()
        ).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        return Response.ok(
                ImagemResponseDTO.fromEntity(service.findById(id))
        ).build();
    }

    @POST
    public Response inserir(@Valid ImagemDTO dto) {
        var imagem = service.create(dto);

        return Response
                .created(URI.create("/imagens/" + imagem.getId()))
                .entity(ImagemResponseDTO.fromEntity(imagem))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(
            @PathParam("id") Long id,
            @Valid ImagemDTO dto) {

        return Response.ok(
                ImagemResponseDTO.fromEntity(service.update(id, dto))
        ).build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        service.delete(id);
        return Response.noContent().build();
    }
}
