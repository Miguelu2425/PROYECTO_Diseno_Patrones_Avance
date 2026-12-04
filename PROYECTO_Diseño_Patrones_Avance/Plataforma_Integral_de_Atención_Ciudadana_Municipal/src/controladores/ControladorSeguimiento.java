package controladores;

import modelos.Expediente;

import java.util.List;

/**
 * SOLID (ISP): interfaz segregada para consulta y seguimiento de estados.
 */
public interface ControladorSeguimiento {

    List<Expediente> listarMisSolicitudes(String dni);

    Expediente avanzarEstado(String codigo);

    String descripcionEstado(String nombreEstado);

    String siguienteEstado(String nombreEstado);

    String situacionEstado(String nombreEstado);
}
