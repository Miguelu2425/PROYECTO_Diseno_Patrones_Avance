package patrones.comportamiento.observer;

import modelos.CambioEstado;
import modelos.EstadosOficiales;
import patrones.creacionales.prototype.EncuestaSatisfaccion;

/**
 * Patrón Observer: cuando el estado llega a "Cerrado", clona una EncuestaSatisfaccion
 * (Patrón Prototype) y notifica el envío al correo del ciudadano.
 */
public class ObservadorEncuesta implements ObservadorTramite {

    private final EncuestaSatisfaccion prototipo;

    public ObservadorEncuesta() {
        this.prototipo = new EncuestaSatisfaccion();
    }

    public ObservadorEncuesta(EncuestaSatisfaccion prototipo) {
        this.prototipo = prototipo != null ? prototipo : new EncuestaSatisfaccion();
    }

    @Override
    public void actualizar(CambioEstado cambio) {
        if (cambio.isEsReversion()) {
            return;
        }
        if (EstadosOficiales.CERRADO.equalsIgnoreCase(cambio.getEstadoNuevo())) {
            EncuestaSatisfaccion copia = prototipo.clone();
            copia.enviarEncuesta();
            System.out.println("[Encuesta] Encuesta de satisfaccion enviada a "
                    + cambio.getCorreo() + " por el expediente " + cambio.getCodigo());
        }
    }
}
