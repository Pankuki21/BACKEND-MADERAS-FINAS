package cl.maderasfinas.reportes.dto;

import cl.maderasfinas.reportes.model.ReporteGuardado;
import java.time.Instant;
import java.time.LocalDate;

public record ReporteGuardadoDto(
    Long id,
    String nombre,
    String descripcion,
    LocalDate desde,
    LocalDate hasta,
    String contenidoJson,
    Instant creadoEn,
    Instant actualizadoEn
) {
    public static ReporteGuardadoDto desde(ReporteGuardado reporte) {
        return new ReporteGuardadoDto(
            reporte.getId(),
            reporte.getNombre(),
            reporte.getDescripcion(),
            reporte.getDesde(),
            reporte.getHasta(),
            reporte.getContenidoJson(),
            reporte.getCreadoEn(),
            reporte.getActualizadoEn()
        );
    }

    public record SolicitudNombre(
        String nombre,
        String descripcion
    ) {
    }
}