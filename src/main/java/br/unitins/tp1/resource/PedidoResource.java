package br.unitins.tp1.resource;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.EntregaDigitalDTO;
import br.unitins.tp1.dto.EntregaDigitalResponseDTO;
import br.unitins.tp1.dto.PedidoResponseDTO;
import br.unitins.tp1.service.PedidoService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/pedidos")
@Authenticated
@AuditarCrud
@Tag(name = "Pedidos")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PedidoResource {

    @Inject
    IdentidadeJwt identidade;

    @Inject
    PedidoService service;

    @POST
    @RolesAllowed({ "COMPRADOR", "ADMINISTRADOR" })
    @APIResponse(responseCode = "201", description = "Pedidos criados, com os dados do pagamento simulado.",
            content = @Content(schema = @Schema(type = SchemaType.ARRAY, implementation = PedidoResponseDTO.class)))
    public Response comprar(@HeaderParam("Idempotency-Key") @Pattern(regexp = "[A-Za-z0-9._-]{1,64}") String chave,
            @NotNull @Valid CompraDTO dto) {
        return Response.status(Response.Status.CREATED)
                .entity(service.comprar(identidade.usuarioId(), chave, dto))
                .build();
    }

    @GET
    @RolesAllowed({ "COMPRADOR", "ADMINISTRADOR" })
    public List<PedidoResponseDTO> historico() {
        return service.historico(identidade.usuarioId());
    }

    @GET
    @Path("/vendas")
    @RolesAllowed({ "VENDEDOR", "ADMINISTRADOR" })
    public List<PedidoResponseDTO> vendas() {
        return service.vendas(identidade.usuarioId());
    }

    @GET
    @Path("/{id}")
    public PedidoResponseDTO consultar(@PathParam("id") @Positive Long id) {
        return service.consultar(identidade.usuarioId(), id);
    }

    @POST
    @Path("/{id}/pagamento/confirmar")
    @RolesAllowed("ADMINISTRADOR")
    @Consumes(MediaType.WILDCARD)
    public PedidoResponseDTO confirmarPagamento(@PathParam("id") @Positive Long id) {
        return service.confirmarPagamento(identidade.usuarioId(), id);
    }

    @GET
    @Path("/pagamentos/pendentes")
    @RolesAllowed("ADMINISTRADOR")
    public List<PedidoResponseDTO> pagamentosPendentes() {
        return service.pagamentosPendentes(identidade.usuarioId());
    }

    @GET
    @Path("/{id}/entrega")
    public EntregaDigitalResponseDTO consultarEntrega(@PathParam("id") @Positive Long id) {
        return service.consultarEntrega(identidade.usuarioId(), id);
    }

    @PUT
    @Path("/{id}/entrega")
    @RolesAllowed({ "VENDEDOR", "ADMINISTRADOR" })
    public EntregaDigitalResponseDTO informarEntrega(
            @PathParam("id") @Positive Long id, @NotNull @Valid EntregaDigitalDTO dto) {
        return service.informarEntrega(identidade.usuarioId(), id, dto);
    }
}
