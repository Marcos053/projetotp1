package br.unitins.tp1.exception;

import java.util.List;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

public class ProblemDetailFactory {

    public static final String PROBLEM_JSON =
        "application/problem+json";

    public static Response build(
            Response.StatusType status,
            String type,
            String title,
            String detail,
            UriInfo uriInfo) {

        return build(status, type, title, detail, uriInfo, null);
    }

    public static Response build(
            Response.StatusType status,
            String type,
            String title,
            String detail,
            UriInfo uriInfo,
            List<ViolationDetail> violations) {

        ProblemDetail problem = new ProblemDetail(
            type,
            title,
            status.getStatusCode(),
            detail,
            uriInfo != null
                ? uriInfo.getRequestUri().getPath()
                : null,
            violations
        );

        return Response.status(status)
            .type(PROBLEM_JSON)
            .entity(problem)
            .build();
    }
}