package patrones.comportamiento.state;

import modelos.EstadosOficiales;

/**
 * Patron State: estado intermedio ("Atendido") - procesado por la municipalidad.
 */
public class EstadoAtendido implements EstadoTramite {

    @Override
    public String getNombre() {
        return EstadosOficiales.ATENDIDO;
    }

    @Override
    public String getDescripcion() {
        return "Atendido por la municipalidad";
    }

    @Override
    public String getSituacion() {
        return "Atendido";
    }

    @Override
    public EstadoTramite siguiente() {
        return new EstadoCerrado();
    }

    @Override
    public boolean esFinal() {
        return false;
    }
}
