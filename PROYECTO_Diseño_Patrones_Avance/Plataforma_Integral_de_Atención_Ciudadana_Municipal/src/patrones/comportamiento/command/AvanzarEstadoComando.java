package patrones.comportamiento.command;

import modelos.BitacoraPlataforma;
import modelos.CambioEstado;
import modelos.Expediente;
import patrones.comportamiento.memento.HistorialMementos;
import patrones.comportamiento.memento.InstantaneaEstado;
import patrones.comportamiento.memento.MementoSeguimiento;
import patrones.comportamiento.observer.PublicadorEventosTramite;
import patrones.comportamiento.state.SeguimientoTramite;
import repositorios.TramiteEscrituraRepositorio;
import repositorios.TramiteLecturaRepositorio;

/**
 * Patrón Command y Memento: encapsula el avance de estado de un expediente
 * y su reversión segura preservando la consistencia del Caretaker ante fallos.
 * SOLID (ISP): depende únicamente de los contratos de lectura y escritura requeridos.
 */
public class AvanzarEstadoComando implements ComandoReversible {

    private final TramiteLecturaRepositorio lecturaRepositorio;
    private final TramiteEscrituraRepositorio escrituraRepositorio;
    private final String codigo;
    private final HistorialMementos historialMementos;
    private final PublicadorEventosTramite publicador;
    private final BitacoraPlataforma bitacora;

    private boolean huboCambio = false;
    private String estadoAnterior;
    private String estadoNuevo;
    private Expediente expedienteActualizado;

    public AvanzarEstadoComando(TramiteLecturaRepositorio lecturaRepositorio,
                                TramiteEscrituraRepositorio escrituraRepositorio,
                                String codigo,
                                HistorialMementos historialMementos,
                                PublicadorEventosTramite publicador,
                                BitacoraPlataforma bitacora) {
        this.lecturaRepositorio = lecturaRepositorio;
        this.escrituraRepositorio = escrituraRepositorio;
        this.codigo = codigo;
        this.historialMementos = historialMementos;
        this.publicador = publicador;
        this.bitacora = bitacora;
    }

    @Override
    public void ejecutar() {
        Expediente expediente = lecturaRepositorio.buscarPorCodigo(codigo);
        SeguimientoTramite seguimiento = new SeguimientoTramite(expediente, publicador, bitacora);

        if (seguimiento.getEstado().esFinal()) {
            seguimiento.avanzar();
            this.huboCambio = false;
            this.expedienteActualizado = expediente;
            return;
        }

        MementoSeguimiento memento = seguimiento.guardar();
        historialMementos.guardar(memento);

        this.estadoAnterior = seguimiento.getEstado().getNombre();
        this.estadoNuevo = seguimiento.proximoEstado().getNombre();

        this.expedienteActualizado = escrituraRepositorio.cambiarEstado(codigo, estadoNuevo);
        seguimiento.avanzar();
        this.huboCambio = true;
    }

    @Override
    public void deshacer() {
        if (!huboCambio) {
            return;
        }

        InstantaneaEstado instantanea = historialMementos.recuperar(codigo);
        if (!(instantanea instanceof MementoSeguimiento)) {
            throw new IllegalStateException("No hay instantanea para deshacer el avance de: " + codigo);
        }
        MementoSeguimiento memento = (MementoSeguimiento) instantanea;

        Expediente actual;
        String estadoRestaurado;
        try {
            actual = lecturaRepositorio.buscarPorCodigo(codigo);
            if (!actual.getEstado().equals(this.estadoNuevo)) {
                throw new IllegalStateException("El estado actual (" + actual.getEstado()
                        + ") no coincide con el estado esperado para revertir (" + estadoNuevo + ")");
            }

            SeguimientoTramite seguimiento = new SeguimientoTramite(actual, publicador, bitacora);
            seguimiento.restaurar(memento);
            estadoRestaurado = seguimiento.getEstado().getNombre();

            this.expedienteActualizado = escrituraRepositorio.cambiarEstado(codigo, estadoRestaurado);
        } catch (RuntimeException ex) {
            historialMementos.guardar(memento);
            throw ex;
        }

        CambioEstado cambioReversion = new CambioEstado(
                codigo,
                this.estadoNuevo,
                estadoRestaurado,
                actual.getNombreCiudadano(),
                actual.getCorreo(),
                actual.getTipoDocumento(),
                true
        );
        if (publicador != null) {
            publicador.notificar(cambioReversion);
        }
    }

    @Override
    public boolean esDeshacible() {
        return huboCambio;
    }

    @Override
    public String getDescripcion() {
        if (estadoAnterior != null && estadoNuevo != null) {
            return "Avanzar " + codigo + ": " + estadoAnterior + " -> " + estadoNuevo;
        }
        return "Avanzar tramite " + codigo;
    }

    public Expediente getExpedienteActualizado() {
        return expedienteActualizado;
    }
}
