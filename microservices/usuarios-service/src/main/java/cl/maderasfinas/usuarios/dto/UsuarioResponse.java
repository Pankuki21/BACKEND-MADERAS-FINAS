package cl.maderasfinas.usuarios.dto;

import cl.maderasfinas.usuarios.model.Rol;
import cl.maderasfinas.usuarios.model.Usuario;

public record UsuarioResponse(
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
    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(
            usuario.getId(),
            usuario.getRun(),
            usuario.getNombre(),
            usuario.getApellidos(),
            usuario.getEmail(),
            usuario.getTelefono(),
            usuario.getRegion(),
            usuario.getComuna(),
            usuario.getDireccion(),
            nombreRol(usuario.getRol())
        );
    }

    private static String nombreRol(Rol rol) {
        return switch (rol) {
            case ADMIN -> "Admin";
            case VENDEDOR -> "Vendedor";
            case CLIENTE -> "Cliente";
        };
    }
}