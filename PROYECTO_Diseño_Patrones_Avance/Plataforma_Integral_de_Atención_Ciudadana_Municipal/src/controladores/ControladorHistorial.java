package controladores;

import java.util.List;

/**
 * SOLID (ISP): interfaz segregada para historial y reversión de comandos (Undo).
 */
public interface ControladorHistorial {

    String deshacerUltimaAccion();

    boolean puedeDeshacer();

    String descripcionUltimaAccion();

    List<String> historialAcciones();
}
