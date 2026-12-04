package modelos;

/**
 * Evento inmutable de dominio para el Patrón Observer:
 * transporta los datos completos de un registro, avance o reversión de estado.
 */
public class CambioEstado {

    private final String codigo;
    private final String estadoAnterior;
    private final String estadoNuevo;
    private final String nombreCiudadano;
    private final String correo;
    private final String tipoTramite;
    private final boolean esReversion;

    /**
     * Patron Observer: constructor estándar para cambios de estado normales (registro o avance).
     */
    public CambioEstado(String codigo, String estadoAnterior, String estadoNuevo,
                        String nombreCiudadano, String correo, String tipoTramite) {
        this(codigo, estadoAnterior, estadoNuevo, nombreCiudadano, correo, tipoTramite, false);
    }

    /**
     * Patron Observer: constructor con indicador de reversión (Command / Memento).
     */
    public CambioEstado(String codigo, String estadoAnterior, String estadoNuevo,
                        String nombreCiudadano, String correo, String tipoTramite,
                        boolean esReversion) {
        this.codigo = codigo;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.nombreCiudadano = nombreCiudadano;
        this.correo = correo;
        this.tipoTramite = tipoTramite;
        this.esReversion = esReversion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public String getNombreCiudadano() {
        return nombreCiudadano;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTipoTramite() {
        return tipoTramite;
    }

    public boolean isEsReversion() {
        return esReversion;
    }
}
