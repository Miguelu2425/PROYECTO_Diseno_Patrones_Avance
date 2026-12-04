package patrones.comportamiento.observer;

import modelos.CambioEstado;
import modelos.CanalBitacora;
import patrones.comportamiento.state.EstadoTramite;
import patrones.comportamiento.state.EstadosTramite;

import java.io.PrintStream;

/**
 * Patrón Observer: canal de consola dedicado exclusivamente a emitir trazas por salida estándar.
 * Implementa {@link ObservadorTramite} y {@link CanalBitacora} para consola CLI.
 */
public class ObservadorConsola implements ObservadorTramite, CanalBitacora {

    private final PrintStream salida;

    public ObservadorConsola() {
        this(System.out);
    }

    public ObservadorConsola(PrintStream salida) {
        this.salida = salida != null ? salida : System.out;
    }

    @Override
    public void registrar(String mensaje) {
        if (mensaje != null) {
            salida.println(mensaje);
        }
    }

    @Override
    public void actualizar(CambioEstado cambio) {
        salida.println(formatearCambio(cambio));
    }

    /**
     * Formatea un evento de cambio de estado en una línea legible de auditoría.
     *
     * @param cambio evento recibido
     * @return texto formateado del evento
     */
    public static String formatearCambio(CambioEstado cambio) {
        EstadoTramite est = EstadosTramite.desdeNombre(cambio.getEstadoNuevo());
        if (cambio.isEsReversion()) {
            return "[Observer] Expediente " + cambio.getCodigo()
                    + " REVERTIDO: " + cambio.getEstadoAnterior() + " -> " + cambio.getEstadoNuevo()
                    + " (" + est.getDescripcion() + ")";
        }
        if (cambio.getEstadoAnterior() == null) {
            return "[Observer] Expediente " + cambio.getCodigo()
                    + " (" + cambio.getTipoTramite() + " - " + cambio.getNombreCiudadano() + ")"
                    + " registrado en estado " + cambio.getEstadoNuevo()
                    + " (" + est.getDescripcion() + ")";
        }
        return "[Observer] Expediente " + cambio.getCodigo()
                + ": " + cambio.getEstadoAnterior() + " -> " + cambio.getEstadoNuevo()
                + " (" + est.getDescripcion() + ")";
    }
}
