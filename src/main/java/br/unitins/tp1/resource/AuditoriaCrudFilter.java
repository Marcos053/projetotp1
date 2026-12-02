package br.unitins.tp1.resource;

import java.net.URI;
import java.util.regex.Pattern;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.logging.Logger;

import jakarta.ws.rs.Path;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.ext.Provider;

@Provider
@AuditarCrud
public class AuditoriaCrudFilter implements ContainerResponseFilter {

    private static final Logger LOG = Logger.getLogger(AuditoriaCrudFilter.class);
    private static final Pattern ID_NUMERICO = Pattern.compile("[0-9]{1,19}");

    @Context
    ResourceInfo resourceInfo;

    @Override
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
        String recurso = resourceInfo.getResourceClass().getAnnotation(Path.class).value();
        String operacao = resourceInfo.getResourceMethod().getName();
        var principal = request.getSecurityContext().getUserPrincipal();
        String usuario = principal instanceof JsonWebToken jwt ? idSeguro(jwt.getSubject()) : "-";
        String alvo = idRecurso(request, response);
        int status = response.getStatus();

        LOG.logf(nivel(status), "crud recurso=%s operacao=%s metodo=%s id=%s usuario=%s status=%d",
                recurso, operacao, request.getMethod(), alvo, usuario, status);
    }

    private static String idRecurso(ContainerRequestContext request, ContainerResponseContext response) {
        String id = request.getUriInfo().getPathParameters().getFirst("id");
        if (id == null && response.getStatus() == 201) {
            URI location = response.getLocation();
            if (location != null) {
                String caminho = location.getPath();
                id = caminho.substring(caminho.lastIndexOf('/') + 1);
            }
        }
        return idSeguro(id);
    }

    private static String idSeguro(String id) {
        return id != null && ID_NUMERICO.matcher(id).matches() ? id : "-";
    }

    private static Logger.Level nivel(int status) {
        if (status >= 500) {
            return Logger.Level.ERROR;
        }
        if (status >= 400) {
            return Logger.Level.WARN;
        }
        return Logger.Level.INFO;
    }
}
