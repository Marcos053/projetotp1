package br.unitins.tp1.exception;

import java.util.Comparator;
import java.util.List;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ConstraintViolationExceptionMapper
        implements ExceptionMapper<ConstraintViolationException> {

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<ViolationDetail> violations = exception.getConstraintViolations()
            .stream()
            .sorted(Comparator.comparing(
                violation -> violation.getPropertyPath().toString()
            ))
            .map(violation -> new ViolationDetail(
                violation.getPropertyPath().toString(),
                violation.getMessage()
            ))
            .toList();

        return ProblemDetailFactory.build(
            Response.Status.BAD_REQUEST,
            "/problems/validation-error",
            "Erro de validacao",
            "Um ou mais campos da requisicao sao invalidos.",
            uriInfo,
            violations
        );
    }
}