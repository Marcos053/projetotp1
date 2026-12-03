package br.unitins.tp1.resource;

import java.net.URI;

import br.unitins.tp1.dto.RedeSocialDTO;
import br.unitins.tp1.dto.RedeSocialResponseDTO;
import br.unitins.tp1.service.RedeSocialService;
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

@Path("/redes-sociais")
@RolesAllowed("ADMINISTRADOR")
@AuditarCrud
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class RedeSocialResource {


@Inject
RedeSocialService service;

@GET
public Response listar() {
    return Response.ok(
            service.findAll()
                    .stream()
                    .map(RedeSocialResponseDTO::fromEntity)
                    .toList()
    ).build();
}

@GET
@Path("/{id}")
public Response buscarPorId(@PathParam("id") Long id) {
    return Response.ok(
            RedeSocialResponseDTO.fromEntity(service.findById(id))
    ).build();
}

@POST
public Response inserir(@Valid RedeSocialDTO dto) {
    var redeSocial = service.create(dto);

    return Response
            .created(URI.create("/redes-sociais/" + redeSocial.getId()))
            .entity(RedeSocialResponseDTO.fromEntity(redeSocial))
            .build();
}

@PUT
@Path("/{id}")
public Response atualizar(
        @PathParam("id") Long id,
        @Valid RedeSocialDTO dto) {

    return Response.ok(
            RedeSocialResponseDTO.fromEntity(service.update(id, dto))
    ).build();
}

@DELETE
@Path("/{id}")
public Response excluir(@PathParam("id") Long id) {
    service.delete(id);
    return Response.noContent().build();
}


}
