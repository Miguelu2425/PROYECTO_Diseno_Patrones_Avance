package patrones.comportamiento.command;

import modelos.BitacoraPlataforma;
import modelos.CambioEstado;
import modelos.Ciudadano;
import modelos.EstadosOficiales;
import modelos.Expediente;
import patrones.comportamiento.memento.HistorialMementos;
import patrones.comportamiento.observer.PublicadorEventosTramite;
import patrones.estructurales.proxy.TramiteProxy;
import repositorios.TramiteEscrituraRepositorio;

/**
 * Patrón Command: encapsula el registro de un trámite ciudadano.
 * SOLID (ISP): depende exclusivamente de {@link TramiteEscrituraRepositorio}.
 */
public class RegistrarTramiteComando implements ComandoReversible {

    private final TramiteEscrituraRepositorio repositorio;
    private final Ciudadano ciudadano;
    private final String tipoTramite;
    private final PublicadorEventosTramite publicador;
    private final HistorialMementos historialMementos;
    private final BitacoraPlataforma bitacora;
    private Expediente expedienteCreado;

    public RegistrarTramiteComando(TramiteEscrituraRepositorio repositorio,
                                   Ciudadano ciudadano,
                                   String tipoTramite,
                                   PublicadorEventosTramite publicador,
                                   HistorialMementos historialMementos,
                                   BitacoraPlataforma bitacora) {
        this.repositorio = repositorio;
        this.ciudadano = ciudadano;
        this.tipoTramite = tipoTramite;
        this.publicador = publicador;
        this.historialMementos = historialMementos;
        this.bitacora = bitacora;
    }

    @Override
    public void ejecutar() {
        registrarBitacora("---Iniciando Mesa de Partes Virtual---");
        new TramiteProxy(ciudadano, tipoTramite, bitacora).procesar();

        this.expedienteCreado = repositorio.registrar(ciudadano, tipoTramite);
        registrarBitacora(this.expedienteCreado.resumenTexto());

        CambioEstado cambioInicial = new CambioEstado(
                expedienteCreado.getCodigo(),
                null,
                EstadosOficiales.EN_REVISION,
                ciudadano.getNombre(),
                ciudadano.getCorreo(),
                tipoTramite
        );
        if (publicador != null) {
            publicador.notificar(cambioInicial);
        }
    }

    @Override
    public void deshacer() {
        if (expedienteCreado == null) {
            throw new IllegalStateException("No se puede deshacer un comando no ejecutado.");
        }
        String codigo = expedienteCreado.getCodigo();
        repositorio.eliminar(codigo);
        if (historialMementos != null) {
            historialMementos.limpiar(codigo);
        }
        registrarBitacora("[Command] Registro deshecho: " + codigo + " eliminado");
    }

    @Override
    public boolean esDeshacible() {
        return expedienteCreado != null;
    }

    @Override
    public String getDescripcion() {
        if (expedienteCreado != null) {
            return "Registrar tramite " + expedienteCreado.getCodigo() + " (" + tipoTramite + ")";
        }
        return "Registrar tramite (" + tipoTramite + ")";
    }

    public Expediente getExpedienteCreado() {
        return expedienteCreado;
    }

    private void registrarBitacora(String mensaje) {
        if (bitacora != null) {
            bitacora.publicar(mensaje);
        }
    }
}
