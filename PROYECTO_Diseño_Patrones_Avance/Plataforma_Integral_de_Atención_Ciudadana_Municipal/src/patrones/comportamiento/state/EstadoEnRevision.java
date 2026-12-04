package patrones.comportamiento.state;

import modelos.EstadosOficiales;

/**
 * Patron State: estado inicial ("En Revision") - en espera de atención vecinal.
 */
public class EstadoEnRevision implements EstadoTramite {

    @Override
    public String getNombre() {
        return EstadosOficiales.EN_REVISION;
    }

    @Override
    public String getDescripcion() {
        return "En espera de atencion";
    }

    @Override
    public String getSituacion() {
        return "En espera";
    }

    @Override
    public EstadoTramite siguiente() {
        return new EstadoAtendido();
    }

    @Override
    public boolean esFinal() {
        return false;
    }
}
