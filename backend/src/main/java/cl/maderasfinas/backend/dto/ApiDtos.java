package cl.maderasfinas.backend.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import cl.maderasfinas.backend.model.*;
import cl.maderasfinas.usuarios.model.UserAccount;

public final class ApiDtos {

    private ApiDtos() {}

    public record LoginRequest(
        String email,
        String password
    ) {}

    public record RegisterRequest(
        String run,
        String nombre,
        String apellidos,
        String email,
        String password,
        String telefono,
        String region,
        String comuna,
        String direccion
    ) {}

    public record UserRequest(
        String run,
        String nombre,
        String apellidos,
        String email,
        String password,
        String tipo,
        String telefono,
        String region,
        String comuna,
        String direccion
    ) {}

    public record UserView(
        Long id,
        String run,
        String nombre,
        String apellidos,
        String email,
        String telefono,
        String region,
        String comuna,
        String direccion,
        String tipo
    ) {
        public static UserView from(UserAccount u) {
            return new UserView(
                u.getId(),
                u.getRun(),
                u.getNombre(),
                u.getApellidos(),
                u.getEmail(),
                u.getTelefono(),
                u.getRegion(),
                u.getComuna(),
                u.getDireccion(),
                switch (u.getRole()) {
                    case ADMIN -> "Admin";
                    case VENDEDOR -> "Vendedor";
                    case CLIENTE -> "Cliente";
                }
            );
        }
    }

    public record OrderItemRequest(
        String codigo,
        int cantidad
    ) {}

    public record OrderRequest(
        String cliente,
        String email,
        String telefono,
        List<OrderItemRequest> articulos
    ) {}

    public record OrderItemView(
        String codigo,
        String nombre,
        BigDecimal precio,
        int cantidad
    ) {}

    public record OrderView(
        String id,
        String cliente,
        String email,
        String telefono,
        List<OrderItemView> articulos,
        BigDecimal total,
        String estado,
        Instant creadoEn
    ) {}
}