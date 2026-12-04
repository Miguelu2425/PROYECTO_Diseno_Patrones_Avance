package patrones.comportamiento.memento;

/**
 * Patrón Memento (interfaz estrecha para el Caretaker):
 * Permite almacenar y recuperar instantáneas sin exponer los detalles internos del estado.
 */
public interface InstantaneaEstado {

    /**
     * Código identificador del expediente al que pertenece la instantánea.
     */
    String getCodigo();
}
