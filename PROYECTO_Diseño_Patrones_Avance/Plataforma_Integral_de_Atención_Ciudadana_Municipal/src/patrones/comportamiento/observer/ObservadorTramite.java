package patrones.comportamiento.observer;

import modelos.CambioEstado;

/**
 * Patrón Observer (Observador):
 * Define el contrato de suscripción para los interesados en eventos y transiciones de estado.
 * SOLID: ISP y DIP - contrato mínimo de una sola operación.
 */
public interface ObservadorTramite {

    /**
     * Notifica al observador un evento de registro, avance o reversión de estado.
     *
     * @param cambio datos del cambio de estado
     */
    void actualizar(CambioEstado cambio);
}
