package cl.maderasfinas.compras.service;

import cl.maderasfinas.compras.dto.ProveedorRequest;
import cl.maderasfinas.compras.model.Proveedor;
import cl.maderasfinas.compras.repository.OrdenCompraRepository;
import cl.maderasfinas.compras.repository.ProveedorRepository;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProveedorService {

    private final ProveedorRepository proveedores;
    private final OrdenCompraRepository ordenes;

    public ProveedorService(
        ProveedorRepository proveedores,
        OrdenCompraRepository ordenes
    ) {
        this.proveedores = proveedores;
        this.ordenes = ordenes;
    }

    @Transactional(readOnly = true)
    public List<Proveedor> all() {
        return proveedores.findAll()
            .stream()
            .sorted((a, b) ->
                a.getRazonSocial().compareToIgnoreCase(b.getRazonSocial())
            )
            .toList();
    }

    @Transactional(readOnly = true)
    public Proveedor byId(Long id) {
        return proveedores.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Proveedor no encontrado"
            ));
    }

    @Transactional
    public Proveedor create(ProveedorRequest request) {
        String rut = normalizarRut(request.rut());

        if (proveedores.existsByRutIgnoreCase(rut)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe un proveedor con ese RUT"
            );
        }

        boolean activo = request.activo() == null || request.activo();

        return proveedores.saveAndFlush(new Proveedor(
            rut,
            limpiar(request.razonSocial()),
            limpiar(request.contacto()),
            limpiar(request.correo()),
            limpiar(request.telefono()),
            limpiar(request.direccion()),
            activo
        ));
    }

    @Transactional
    public Proveedor update(Long id, ProveedorRequest request) {
        Proveedor proveedor = byId(id);
        String rut = normalizarRut(request.rut());

        proveedores.findByRutIgnoreCase(rut).ifPresent(existente -> {
            if (!existente.getId().equals(id)) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El RUT pertenece a otro proveedor"
                );
            }
        });

        boolean activo = request.activo() == null
            ? proveedor.isActivo()
            : request.activo();

        proveedor.actualizar(
            rut,
            limpiar(request.razonSocial()),
            limpiar(request.contacto()),
            limpiar(request.correo()),
            limpiar(request.telefono()),
            limpiar(request.direccion()),
            activo
        );

        return proveedores.saveAndFlush(proveedor);
    }

    @Transactional
    public void delete(Long id) {
        Proveedor proveedor = byId(id);

        if (ordenes.existsByProveedor_Id(id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede eliminar un proveedor asociado a compras"
            );
        }

        proveedores.delete(proveedor);
        proveedores.flush();
    }

    private String normalizarRut(String rut) {
        return limpiar(rut)
            .replace(".", "")
            .replace("-", "")
            .toUpperCase();
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}