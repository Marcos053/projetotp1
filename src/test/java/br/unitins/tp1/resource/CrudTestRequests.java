package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;

import java.util.Set;

import io.restassured.specification.RequestSpecification;
import io.smallrye.jwt.build.Jwt;

final class CrudTestRequests {

    private CrudTestRequests() {
    }

    static RequestSpecification comoAdministrador() {
        return given().auth().oauth2(token("ADMINISTRADOR"));
    }

    static String token(String papel) {
        return Jwt.subject("17").groups(Set.of(papel)).sign();
    }
}
