package modelos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Excepción de dominio asociada al Patrón Proxy: se lanza cuando una solicitud ciudadana
 * incumple las reglas de negocio o autorización exigidas antes del procesamiento.
 */
public class SolicitudRechazadaException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private final ArrayList<String> motivos;

    /**
     * Construye la excepción a partir de una lista de motivos de rechazo.
     *
     * @param motivos lista de motivos detectados
     */
    public SolicitudRechazadaException(List<String> motivos) {
        super(motivos != null && !motivos.isEmpty() ? String.join("; ", motivos) : "Solicitud rechazada");
        this.motivos = motivos != null ? new ArrayList<>(motivos) : new ArrayList<>();
    }

    /**
     * Construye la excepción para un motivo individual de rechazo.
     *
     * @param motivo descripción del rechazo
     */
    public SolicitudRechazadaException(String motivo) {
        this(Collections.singletonList(motivo));
    }

    /**
     * Obtiene la lista inmutable de motivos del rechazo.
     *
     * @return lista de motivos
     */
    public List<String> getMotivos() {
        return Collections.unmodifiableList(motivos);
    }
}
