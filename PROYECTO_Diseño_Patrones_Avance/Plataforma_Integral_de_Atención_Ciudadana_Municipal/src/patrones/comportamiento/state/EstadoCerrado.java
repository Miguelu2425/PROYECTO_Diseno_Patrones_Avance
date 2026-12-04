package patrones.comportamiento.state;

import modelos.EstadosOficiales;

/**
 * Patron State: estado terminal ("Cerrado") - trámite finalizado.
 */
public class EstadoCerrado implements EstadoTramite {

    @Override
    public String getNombre() {
        return EstadosOficiales.CERRADO;
    }

    @Override
    public String getDescripcion() {
        return "Tramite finalizado";
    }

    @Override
    public String getSituacion() {
        return "Finalizado";
    }

    @Override
    public EstadoTramite siguiente() {
        return this;
    }

    @Override
    public boolean esFinal() {
        return true;
    }
}
