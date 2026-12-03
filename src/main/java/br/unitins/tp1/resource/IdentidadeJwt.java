package br.unitins.tp1.resource;

import org.eclipse.microprofile.jwt.JsonWebToken;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotAuthorizedException;

@RequestScoped
public class IdentidadeJwt {

    @Inject
    JsonWebToken jwt;

    public Long usuarioId() {
        try {
            return Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new NotAuthorizedException("Bearer");
        }
    }
}
