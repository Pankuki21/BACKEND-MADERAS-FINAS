package cl.maderasfinas.usuarios.controller;

import cl.maderasfinas.usuarios.dto.LoginRequest;
import cl.maderasfinas.usuarios.dto.RegisterRequest;
import cl.maderasfinas.usuarios.dto.UsuarioResponse;
import cl.maderasfinas.usuarios.model.Usuario;
import cl.maderasfinas.usuarios.repository.UsuarioRepository;
import cl.maderasfinas.usuarios.service.AuthService;
import cl.maderasfinas.usuarios.service.TokenService;
import jakarta.validation.Valid;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;
    private final UsuarioRepository usuarios;

    public AuthController(
        AuthService authService,
        TokenService tokenService,
        UsuarioRepository usuarios
    ) {
        this.authService = authService;
        this.tokenService = tokenService;
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, UsuarioResponse>> login(
        @Valid @RequestBody LoginRequest request
    ) {
        Usuario usuario = authService.authenticate(
            request.email(),
            request.password()
        );

        return ResponseEntity.ok()
            .header(
                HttpHeaders.SET_COOKIE,
                tokenService.cookie(tokenService.issue(usuario))
            )
            .body(Map.of("usuario", UsuarioResponse.desde(usuario)));
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, UsuarioResponse>> register(
        @Valid @RequestBody RegisterRequest request
    ) {
        Usuario usuario = authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED)
            .header(
                HttpHeaders.SET_COOKIE,
                tokenService.cookie(tokenService.issue(usuario))
            )
            .body(Map.of("usuario", UsuarioResponse.desde(usuario)));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, UsuarioResponse>> me(
        Authentication authentication
    ) {
        if (!autenticado(authentication)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return usuarios
            .findByEmailIgnoreCase(authentication.getName())
            .filter(Usuario::isActivo)
            .map(usuario -> ResponseEntity.ok(
                Map.of("usuario", UsuarioResponse.desde(usuario))
            ))
            .orElseGet(() ->
                ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
            );
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, UsuarioResponse>> refresh(
        Authentication authentication
    ) {
        if (!autenticado(authentication)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return usuarios
            .findByEmailIgnoreCase(authentication.getName())
            .filter(Usuario::isActivo)
            .map(usuario -> ResponseEntity.ok()
                .header(
                    HttpHeaders.SET_COOKIE,
                    tokenService.cookie(tokenService.issue(usuario))
                )
                .body(Map.of(
                    "usuario",
                    UsuarioResponse.desde(usuario)
                )))
            .orElseGet(() ->
                ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
            );
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Boolean>> logout() {
        return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, tokenService.clearCookie())
            .body(Map.of("ok", true));
    }

    private boolean autenticado(Authentication authentication) {
        return authentication != null
            && authentication.isAuthenticated()
            && !"anonymousUser".equals(authentication.getName());
    }
}