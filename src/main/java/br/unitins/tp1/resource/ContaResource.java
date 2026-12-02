package br.unitins.tp1.resource;

import java.net.URI;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.EditarPerfilDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.PerfilResponseDTO;
import br.unitins.tp1.service.UsuarioService;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/conta")
@Tag(name = "Conta")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ContaResource {

    @Inject
    UsuarioService service;

    @Inject
    JsonWebToken jwt;

    @POST
    @Path("/cadastro/simples")
    public Response cadastrarSimples(@NotNull @Valid CadastroSimplesDTO dto) {
        return contaCriada(service.cadastrar(dto));
    }

    @POST
    @Path("/cadastro/completo")
    public Response cadastrarCompleto(@NotNull @Valid CadastroCompletoDTO dto) {
        return contaCriada(service.cadastrar(dto));
    }

    @POST
    @Path("/login")
    public Response login(@NotNull @Valid LoginDTO dto) {
        return Response.ok(service.autenticar(dto))
                .header("Cache-Control", "no-store")
                .build();
    }

    @GET
    @Path("/perfil")
    @Authenticated
    public PerfilResponseDTO perfil() {
        return service.consultarPerfil(usuarioLogado());
    }

    @PUT
    @Path("/perfil")
    @Authenticated
    public PerfilResponseDTO editarPerfil(@NotNull @Valid EditarPerfilDTO dto) {
        return service.editarPerfil(usuarioLogado(), dto);
    }

    @PUT
    @Path("/senha")
    @Authenticated
    public Response alterarSenha(@NotNull @Valid AlterarSenhaDTO dto) {
        service.alterarSenha(usuarioLogado(), dto);
        return Response.noContent().build();
    }

    private Long usuarioLogado() {
        try {
            return Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new NotAuthorizedException("Bearer");
        }
    }

    private static Response contaCriada(PerfilResponseDTO conta) {
        return Response.created(URI.create("/conta/perfil")).entity(conta).build();
    }
}
