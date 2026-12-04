package patrones.comportamiento.state;

/**
 * Patrón State (Comportamiento):
 * Define el contrato, atributos de presentación y transiciones de estado de un trámite municipal.
 * GRASP: Experto en Información y Polimorfismo.
 */
public interface EstadoTramite {

    /**
     * Devuelve el nombre oficial del estado ("En Revision", "Atendido", "Cerrado").
     */
    String getNombre();

    /**
     * Descripción legible de la fase actual del trámite.
     */
    String getDescripcion();

    /**
     * Situación resumida para mostrar en la tabla de seguimiento ("En espera", "Atendido", "Finalizado").
     */
    String getSituacion();

    /**
     * Calcula la siguiente transición polimórfica en el ciclo de vida del trámite.
     */
    EstadoTramite siguiente();

    /**
     * Indica si el estado es terminal y no admite avances posteriores.
     */
    boolean esFinal();
}
