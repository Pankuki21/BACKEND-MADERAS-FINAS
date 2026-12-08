package cl.maderasfinas.usuarios.service;

import cl.maderasfinas.usuarios.model.Rol;
import cl.maderasfinas.usuarios.model.Usuario;
import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final boolean cookieSecure;

    public TokenService(
        JwtEncoder encoder,
        @Value("${app.jwt.cookie-secure:false}") boolean cookieSecure
    ) {
        this.encoder = encoder;
        this.cookieSecure = cookieSecure;
    }

    public String issue(Usuario usuario) {
        Instant ahora = Instant.now();
        String rol = "ROLE_" + usuario.getRol().name();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("maderas-finas")
            .issuedAt(ahora)
            .expiresAt(ahora.plusSeconds(14400))
            .subject(usuario.getEmail())
            .claim("roles", List.of(rol))
            .claim("nombre", usuario.getNombre())
            .claim("tipo", tipoUsuario(usuario.getRol()))
            .build();

        JwsHeader header = JwsHeader
            .with(MacAlgorithm.HS256)
            .build();

        return encoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    public String cookie(String token) {
        return "ACCESS_TOKEN=" + token
            + "; Path=/; HttpOnly; SameSite=Strict; Max-Age=14400"
            + (cookieSecure ? "; Secure" : "");
    }

    public String clearCookie() {
        return "ACCESS_TOKEN=; Path=/; HttpOnly; SameSite=Strict; Max-Age=0"
            + (cookieSecure ? "; Secure" : "");
    }

    private String tipoUsuario(Rol rol) {
        return switch (rol) {
            case ADMIN -> "Admin";
            case VENDEDOR -> "Vendedor";
            case CLIENTE -> "Cliente";
        };
    }
}