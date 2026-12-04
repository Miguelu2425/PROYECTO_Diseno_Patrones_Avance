package patrones.comportamiento.observer;

import modelos.CambioEstado;
import patrones.estructurales.bridge.AlertaCiudadano;
import patrones.estructurales.bridge.CanalCorreo;
import patrones.estructurales.decorator.Notificador;
import patrones.estructurales.decorator.NotificadorBase;
import patrones.estructurales.decorator.NotificadorSMS;

/**
 * Patrón Observer: notifica al ciudadano ante cambios de estado usando Bridge y Decorator.
 */
public class ObservadorCiudadano implements ObservadorTramite {

    @Override
    public void actualizar(CambioEstado cambio) {
        String mensaje;
        if (cambio.isEsReversion()) {
            mensaje = "Su tramite " + cambio.getCodigo()
                    + " fue corregido al estado " + cambio.getEstadoNuevo();
        } else {
            mensaje = "Su tramite " + cambio.getCodigo()
                    + " paso al estado " + cambio.getEstadoNuevo();
        }

        new AlertaCiudadano(new CanalCorreo()).enviar(mensaje);

        Notificador notificador = new NotificadorSMS(new NotificadorBase());
        notificador.enviar(mensaje);
    }
}
