package patrones.estructurales.facade;

import modelos.CanalBitacora;
import modelos.Ciudadano;
import modelos.Expediente;
import modelos.ResultadoImportacion;
import patrones.comportamiento.observer.ObservadorTramite;

import java.util.List;

/**
 * SOLID (DIP): abstracción del subsistema de Mesa de Partes que desacopla
 * al Controlador MVC de la implementación concreta {@link MesaPartesFacade}.
 */
public interface ServicioMesaPartes {

    void agregarObservador(ObservadorTramite observador);

    void registrarCanalActividad(CanalBitacora canal);

    void registrarActividad(String mensaje);

    Expediente registrarNuevoTramite(Ciudadano ciudadano, String tipoTramite);

    ResultadoImportacion importarQuejasAntiguas();

    Expediente avanzarEstado(String codigo);

    String deshacerUltimaAccion();

    boolean puedeDeshacer();

    String descripcionUltimaAccion();

    List<String> historialAcciones();

    List<Expediente> listarTramites(String dniOpcional);

    String descripcionRepositorio();

    String probarConexion();

    String nombreMunicipio();

    String descripcionEstado(String nombreEstado);

    String siguienteEstado(String nombreEstado);

    String situacionEstado(String nombreEstado);

    void ejecutarDemostracionPatrones();
}
