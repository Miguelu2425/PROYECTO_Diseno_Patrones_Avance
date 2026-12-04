package patrones.comportamiento.memento;

/**
 * Patrón Memento: instantánea inmutable del estado interno de un expediente
 * en un momento determinado, permitiendo restaurar su estado previo.
 */
public class MementoSeguimiento implements InstantaneaEstado {

    private final String codigo;
    private final String nombreEstado;

    /**
     * Crea una instantánea con código de expediente y nombre del estado oficial.
     *
     * @param codigo       código del expediente
     * @param nombreEstado nombre oficial del estado
     */
    public MementoSeguimiento(String codigo, String nombreEstado) {
        this.codigo = codigo;
        this.nombreEstado = nombreEstado;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    public String getNombreEstado() {
        return nombreEstado;
    }

    @Override
    public String toString() {
        return "MementoSeguimiento{codigo='" + codigo + "', nombreEstado='" + nombreEstado + "'}";
    }
}
