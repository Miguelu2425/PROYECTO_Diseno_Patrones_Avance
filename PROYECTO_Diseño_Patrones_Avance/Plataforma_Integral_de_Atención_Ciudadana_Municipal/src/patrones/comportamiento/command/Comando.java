package patrones.comportamiento.command;

/**
 * Patrón Command (Comportamiento):
 * Contrato mínimo (SOLID ISP) para operaciones ejecutables encapsuladas como objetos.
 */
public interface Comando {

    /**
     * Ejecuta la operación encapsulada.
     */
    void ejecutar();

    /**
     * Retorna una descripción legible de la acción para historial y trazas.
     *
     * @return descripción de la operación
     */
    String getDescripcion();
}
