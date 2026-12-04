package patrones.comportamiento.command;

/**
 * Patrón Command + SOLID (ISP):
 * Extensión segregada únicamente para comandos que admiten reversión (Undo).
 * Evita forzar implementaciones vacías de {@code deshacer()} o el uso de {@code instanceof}
 * sobre clases concretas en el invocador.
 */
public interface ComandoReversible extends Comando {

    /**
     * Revierte la operación ejecutada.
     */
    void deshacer();

    /**
     * Indica polimórficamente si tras la ejecución la operación generó cambios reversibles.
     *
     * @return {@code true} si debe apilarse en el historial de deshacer
     */
    boolean esDeshacible();
}
