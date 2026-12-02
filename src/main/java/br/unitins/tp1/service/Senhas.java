package br.unitins.tp1.service;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.security.MessageDigest;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.ws.rs.BadRequestException;

final class Senhas {

    private static final String PREFIXO = "{bcrypt}";
    static final String HASH_DE_VERIFICACAO = gerarHash("verificacao-sem-conta");

    private Senhas() {
    }

    static String gerarHash(String senha) {
        if (!aceitaBcrypt(senha)) {
            throw new BadRequestException("A senha deve ter no máximo 72 bytes em UTF-8 e não pode conter caracteres nulos.");
        }
        return PREFIXO + BcryptUtil.bcryptHash(senha);
    }

    static boolean confere(String senha, String armazenada) {
        if (armazenada.startsWith(PREFIXO)) {
            return aceitaBcrypt(senha) && BcryptUtil.matches(senha, armazenada.substring(PREFIXO.length()));
        }
        return MessageDigest.isEqual(senha.getBytes(UTF_8), armazenada.getBytes(UTF_8));
    }

    static boolean podeMigrar(String senha, String armazenada) {
        return !armazenada.startsWith(PREFIXO) && aceitaBcrypt(senha);
    }

    private static boolean aceitaBcrypt(String senha) {
        return senha.getBytes(UTF_8).length <= 72 && senha.indexOf('\0') == -1;
    }
}
