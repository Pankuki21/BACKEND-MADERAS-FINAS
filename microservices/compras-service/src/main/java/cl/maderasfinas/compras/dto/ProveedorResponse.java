package cl.maderasfinas.compras.dto;

import cl.maderasfinas.compras.model.Proveedor;

public record ProveedorResponse(
    Long id,
    String rut,
    String razonSocial,
    String contacto,
    String correo,
    String telefono,
    String direccion,
    boolean activo
) {
    public static ProveedorResponse desde(Proveedor proveedor) {
        return new ProveedorResponse(
            proveedor.getId(),
            proveedor.getRut(),
            proveedor.getRazonSocial(),
            proveedor.getContacto(),
            proveedor.getCorreo(),
            proveedor.getTelefono(),
            proveedor.getDireccion(),
            proveedor.isActivo()
        );
    }
}