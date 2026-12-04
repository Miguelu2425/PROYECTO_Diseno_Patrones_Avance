package patrones.estructurales.facade;

import modelos.BitacoraPlataforma;
import modelos.CanalBitacora;
import modelos.Ciudadano;
import modelos.Expediente;
import modelos.ResultadoImportacion;
import patrones.comportamiento.command.AvanzarEstadoComando;
import patrones.comportamiento.command.InvocadorComandos;
import patrones.comportamiento.command.RegistrarTramiteComando;
import patrones.comportamiento.memento.HistorialMementos;
import patrones.comportamiento.observer.ObservadorCiudadano;
import patrones.comportamiento.observer.ObservadorConsola;
import patrones.comportamiento.observer.ObservadorEncuesta;
import patrones.comportamiento.observer.ObservadorTramite;
import patrones.comportamiento.observer.PublicadorEventosTramite;
import patrones.comportamiento.state.EstadoTramite;
import patrones.comportamiento.state.EstadosTramite;
import patrones.creacionales.singleton.ConfiguracionPlataforma;
import patrones.estructurales.adapter.SistemaAntiguoQuejas;
import repositorios.RepositorioFactory;
import repositorios.TramiteRepositorio;

import java.util.Arrays;
import java.util.List;

/**
 * Patrón Facade: punto de entrada único del subsistema de atención ciudadana.
 * Coordina Command, Memento, Observer, Proxy, State, Adapter, Composite y Repository.
 */
public class MesaPartesFacade implements ServicioMesaPartes {

    private final TramiteRepositorio repositorio;
    private final BitacoraPlataforma bitacora;
    private final PublicadorEventosTramite publicador;
    private final InvocadorComandos invocador;
    private final HistorialMementos historialMementos = new HistorialMementos();
    private final CoordinadorImportacion coordinadorImportacion;
    private final DemostradorPatronesServicio demostrador = new DemostradorPatronesServicio();

    public MesaPartesFacade() {
        this(RepositorioFactory.crear());
    }

    public MesaPartesFacade(TramiteRepositorio repositorio) {
        this(repositorio, Arrays.asList(
                new ObservadorConsola(),
                new ObservadorCiudadano(),
                new ObservadorEncuesta()
        ));
    }

    public MesaPartesFacade(TramiteRepositorio repositorio, List<ObservadorTramite> observadoresIniciales) {
        this(repositorio, observadoresIniciales, new BitacoraPlataforma());
        // En entorno CLI o por defecto, conectar el observador de consola si está presente
        for (ObservadorTramite obs : publicador.obtenerObservadores()) {
            if (obs instanceof CanalBitacora) {
                this.bitacora.suscribir((CanalBitacora) obs);
            }
        }
    }

    public MesaPartesFacade(TramiteRepositorio repositorio,
                            List<ObservadorTramite> observadoresIniciales,
                            BitacoraPlataforma bitacora) {
        this.repositorio = repositorio;
        this.bitacora = bitacora != null ? bitacora : new BitacoraPlataforma();
        this.publicador = new PublicadorEventosTramite(this.bitacora);
        this.publicador.agregarTodos(observadoresIniciales);
        this.invocador = new InvocadorComandos(this.bitacora);
        this.coordinadorImportacion = new CoordinadorImportacion(new SistemaAntiguoQuejas(), this.bitacora);
    }

    @Override
    public void agregarObservador(ObservadorTramite observador) {
        publicador.agregarObservador(observador);
    }

    @Override
    public void registrarCanalActividad(CanalBitacora canal) {
        bitacora.suscribir(canal);
        if (canal instanceof ObservadorTramite) {
            publicador.agregarObservador((ObservadorTramite) canal);
        }
    }

    @Override
    public void registrarActividad(String mensaje) {
        bitacora.publicar(mensaje);
    }

    @Override
    public Expediente registrarNuevoTramite(Ciudadano ciudadano, String tipoTramite) {
        RegistrarTramiteComando comando = new RegistrarTramiteComando(
                repositorio,
                ciudadano,
                tipoTramite,
                publicador,
                historialMementos,
                bitacora
        );
        invocador.ejecutar(comando);
        return comando.getExpedienteCreado();
    }

    @Override
    public ResultadoImportacion importarQuejasAntiguas() {
        return coordinadorImportacion.importar(this::registrarNuevoTramite);
    }

    @Override
    public Expediente avanzarEstado(String codigo) {
        AvanzarEstadoComando comando = new AvanzarEstadoComando(
                repositorio,
                repositorio,
                codigo,
                historialMementos,
                publicador,
                bitacora
        );
        invocador.ejecutar(comando);
        return comando.getExpedienteActualizado();
    }

    @Override
    public String deshacerUltimaAccion() {
        return invocador.deshacerUltimo();
    }

    @Override
    public boolean puedeDeshacer() {
        return invocador.hayAccionesParaDeshacer();
    }

    @Override
    public String descripcionUltimaAccion() {
        return invocador.descripcionUltimaAccion();
    }

    @Override
    public List<String> historialAcciones() {
        return invocador.historial();
    }

    @Override
    public List<Expediente> listarTramites(String dniOpcional) {
        return repositorio.listar(dniOpcional);
    }

    @Override
    public String descripcionRepositorio() {
        return repositorio.descripcionOrigen();
    }

    @Override
    public String probarConexion() {
        String resultado = repositorio.verificarConexion();
        bitacora.publicar(resultado);
        return resultado;
    }

    @Override
    public String nombreMunicipio() {
        return ConfiguracionPlataforma.getInstancia().getNombreMunicipio();
    }

    @Override
    public String descripcionEstado(String nombreEstado) {
        if (nombreEstado == null) {
            return "Estado no especificado";
        }
        try {
            return EstadosTramite.desdeNombre(nombreEstado).getDescripcion();
        } catch (Exception ex) {
            return "Estado desconocido: " + nombreEstado;
        }
    }

    @Override
    public String siguienteEstado(String nombreEstado) {
        if (nombreEstado == null) {
            return "-";
        }
        try {
            EstadoTramite estado = EstadosTramite.desdeNombre(nombreEstado);
            return estado.esFinal() ? "-" : estado.siguiente().getNombre();
        } catch (Exception ex) {
            return "-";
        }
    }

    @Override
    public String situacionEstado(String nombreEstado) {
        if (nombreEstado == null) {
            return "Desconocido";
        }
        try {
            return EstadosTramite.desdeNombre(nombreEstado).getSituacion();
        } catch (Exception ex) {
            return nombreEstado;
        }
    }

    @Override
    public void ejecutarDemostracionPatrones() {
        demostrador.ejecutar(bitacora, this);
    }
}
