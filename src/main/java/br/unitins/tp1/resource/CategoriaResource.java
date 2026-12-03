package br.unitins.tp1.resource;

import java.net.URI;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.unitins.tp1.dto.CategoriaDTO;
import br.unitins.tp1.dto.CategoriaResponseDTO;
import br.unitins.tp1.service.CategoriaService;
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

@Path("/categorias")
@RolesAllowed("ADMINISTRADOR")
@AuditarCrud
@Tag(name = "Categorias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoriaResource {

    @Inject
    CategoriaService service;

    @GET
    @RolesAllowed({ "VENDEDOR", "ADMINISTRADOR" })
    public Response listar() {

        return Response.ok(
                service.findAll()
                        .stream()
                        .map(CategoriaResponseDTO::fromEntity)
                        .toList()
        ).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({ "VENDEDOR", "ADMINISTRADOR" })
    public Response buscarPorId(@PathParam("id") Long id) {

        return Response.ok(
                CategoriaResponseDTO.fromEntity(
                        service.findById(id)
                )
        ).build();
    }

    @POST
    public Response inserir(@Valid CategoriaDTO dto) {

        var categoria = service.create(dto);

        return Response
                .created(URI.create("/categorias/" + categoria.getId()))
                .entity(CategoriaResponseDTO.fromEntity(categoria))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(
            @PathParam("id") Long id,
            @Valid CategoriaDTO dto) {

        return Response.ok(
                CategoriaResponseDTO.fromEntity(
                        service.update(id, dto)
                )
        ).build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {

        service.delete(id);

        return Response.noContent().build();
    }
}
