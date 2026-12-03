package br.unitins.tp1.service;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import br.unitins.tp1.dto.RecuperarSenhaDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.model.StatusUsuario;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.reactive.ReactiveMailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;

@ApplicationScoped
public class RecuperacaoSenhaService {

    private static final Logger LOG = Logger.getLogger(RecuperacaoSenhaService.class);
    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final Duration VALIDADE = Duration.ofMinutes(30);

    @Inject
    UsuarioRepository usuarios;

    @Inject
    Event<EnvioRecuperacao> envios;

    @Inject
    ReactiveMailer mailer;

    @ConfigProperty(name = "marketplace.recuperacao.url-base")
    String urlBase;

    @Transactional
    public void solicitar(RecuperarSenhaDTO dto) {
        usuarios.findByEmailComBloqueio(UsuarioServiceImpl.normalizarEmail(dto.email()))
                .filter(usuario -> usuario.getStatus() == StatusUsuario.ATIVO)
                .ifPresent(usuario -> {
                    byte[] valor = new byte[32];
                    ALEATORIO.nextBytes(valor);
                    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(valor);
                    usuario.definirRecuperacaoSenha(hash(token), Instant.now().plus(VALIDADE));
                    envios.fire(new EnvioRecuperacao(usuario.getEmail(), token));
                });
    }

    @Transactional
    public void redefinir(RedefinirSenhaDTO dto) {
        Usuario usuario = usuarios.findByRecuperacaoSenhaComBloqueio(hash(dto.token()))
                .filter(conta -> conta.getStatus() == StatusUsuario.ATIVO
                        && conta.getRecuperacaoSenhaExpiraEm() != null
                        && conta.getRecuperacaoSenhaExpiraEm().isAfter(Instant.now()))
                .orElseThrow(() -> new BadRequestException("O token de recuperação é inválido ou expirou."));
        usuario.setSenha(Senhas.gerarHash(dto.novaSenha()));
        usuario.limparRecuperacaoSenha();
        LOG.infof("Senha redefinida para o usuário %d.", usuario.getId());
    }

    void enviar(@Observes(during = TransactionPhase.AFTER_SUCCESS) EnvioRecuperacao envio) {
        String link = urlBase + "#token=" + envio.token();
        String texto = "Abra o link a seguir para redefinir sua senha no marketplace. "
                + "Ele é válido por 30 minutos.\n\n" + link;
        mailer.send(Mail.withText(envio.email(), "Redefinição de senha", texto))
                .subscribe().with(ignorado -> { },
                        falha -> LOG.warn("Falha ao enviar o e-mail de recuperação de senha."));
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível.", e);
        }
    }

    record EnvioRecuperacao(String email, String token) {
    }
}
