package patrones.comportamiento.state;

import modelos.BitacoraPlataforma;
import modelos.CambioEstado;
import modelos.Expediente;
import patrones.comportamiento.memento.MementoSeguimiento;
import patrones.comportamiento.observer.ObservadorTramite;
import patrones.comportamiento.observer.PublicadorEventosTramite;

/**
 * Patrón State (Contexto) y Patrón Memento (Originator):
 * Administra el estado actual del expediente, calcula sus transiciones y genera/restaura
 * instantáneas Memento. Delega la difusión de eventos en {@link PublicadorEventosTramite}.
 * GRASP: Experto en Información.
 */
public class SeguimientoTramite {

    private final Expediente expediente;
    private EstadoTramite estado;
    private final PublicadorEventosTramite publicador;
    private final BitacoraPlataforma bitacora;

    public SeguimientoTramite(Expediente expediente) {
        this(expediente, null, null);
    }

    public SeguimientoTramite(Expediente expediente,
                              PublicadorEventosTramite publicador,
                              BitacoraPlataforma bitacora) {
        this.expediente = expediente;
        this.estado = EstadosTramite.desdeNombre(expediente.getEstado());
        this.bitacora = bitacora;
        this.publicador = publicador != null ? publicador : new PublicadorEventosTramite(bitacora);
    }

    public EstadoTramite getEstado() {
        return estado;
    }

    /**
     * Patron Memento: crea una instantánea inmutable del estado actual.
     */
    public MementoSeguimiento guardar() {
        MementoSeguimiento memento = new MementoSeguimiento(
                expediente.getCodigo(),
                estado.getNombre()
        );
        registrarTraza("[Memento] Instantanea guardada: " + expediente.getCodigo()
                + " estado=" + estado.getNombre());
        return memento;
    }

    /**
     * Patron Memento: restaura el estado interno a partir de una instantánea validada.
     */
    public void restaurar(MementoSeguimiento m) {
        if (m == null) {
            throw new IllegalArgumentException("El memento no puede ser nulo.");
        }
        if (!expediente.getCodigo().equals(m.getCodigo())) {
            throw new IllegalArgumentException("El memento pertenece al expediente "
                    + m.getCodigo() + ", no a " + expediente.getCodigo());
        }
        this.estado = EstadosTramite.desdeNombre(m.getNombreEstado());
        registrarTraza("[Memento] Estado restaurado: " + expediente.getCodigo()
                + " estado=" + estado.getNombre());
    }

    public EstadoTramite proximoEstado() {
        return estado.siguiente();
    }

    public void agregarObservador(ObservadorTramite o) {
        publicador.agregarObservador(o);
    }

    /**
     * Patron State: avanza al siguiente estado polimórficamente y notifica el cambio.
     *
     * @return true si ocurrió transición; false si ya estaba en estado terminal
     */
    public boolean avanzar() {
        if (estado.esFinal()) {
            registrarTraza("Mensaje: el tramite " + expediente.getCodigo() + " ya esta Cerrado");
            return false;
        }

        EstadoTramite anterior = this.estado;
        this.estado = this.estado.siguiente();

        CambioEstado cambio = new CambioEstado(
                expediente.getCodigo(),
                anterior.getNombre(),
                this.estado.getNombre(),
                expediente.getNombreCiudadano(),
                expediente.getCorreo(),
                expediente.getTipoDocumento()
        );
        publicador.notificar(cambio);
        return true;
    }

    private void registrarTraza(String mensaje) {
        if (bitacora != null) {
            bitacora.publicar(mensaje);
        }
    }
}
