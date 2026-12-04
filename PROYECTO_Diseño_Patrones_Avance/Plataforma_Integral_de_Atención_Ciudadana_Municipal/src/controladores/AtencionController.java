package controladores;

import modelos.CanalBitacora;
import modelos.Ciudadano;
import modelos.Expediente;
import modelos.ResultadoImportacion;
import patrones.estructurales.facade.MesaPartesFacade;
import patrones.estructurales.facade.ServicioMesaPartes;

import java.util.List;

/**
 * Controlador MVC (GRASP Controlador):
 * Intermediario exclusivo entre las vistas Swing y {@link ServicioMesaPartes}.
 * SOLID (ISP): implementa interfaces segregadas por caso de uso para cada panel.
 * SOLID (DIP): depende exclusivamente de la abstracción {@link ServicioMesaPartes}.
 */
public class AtencionController implements
        ControladorRegistro,
        ControladorImportacion,
        ControladorSeguimiento,
        ControladorHistorial,
        ControladorSistema,
        ControladorDemostracion,
        ControladorBitacora {

    private final ServicioMesaPartes mesaPartes;

    public AtencionController() {
        this(new MesaPartesFacade());
    }

    public AtencionController(ServicioMesaPartes mesaPartes) {
        if (mesaPartes == null) {
            throw new IllegalArgumentException("ServicioMesaPartes no puede ser nulo.");
        }
        this.mesaPartes = mesaPartes;
    }

    @Override
    public Expediente atenderCiudadano(String dni, String nombre, String correo, String tramite) {
        Ciudadano ciudadano = new Ciudadano(dni, nombre, correo);
        return mesaPartes.registrarNuevoTramite(ciudadano, tramite);
    }

    @Override
    public ResultadoImportacion importarQuejasAntiguas() {
        return mesaPartes.importarQuejasAntiguas();
    }

    @Override
    public Expediente avanzarEstado(String codigo) {
        return mesaPartes.avanzarEstado(codigo);
    }

    @Override
    public List<Expediente> listarMisSolicitudes(String dni) {
        return mesaPartes.listarTramites(dni);
    }

    @Override
    public String estadoConexion() {
        return mesaPartes.descripcionRepositorio();
    }

    @Override
    public String deshacerUltimaAccion() {
        return mesaPartes.deshacerUltimaAccion();
    }

    @Override
    public boolean puedeDeshacer() {
        return mesaPartes.puedeDeshacer();
    }

    @Override
    public String descripcionUltimaAccion() {
        return mesaPartes.descripcionUltimaAccion();
    }

    @Override
    public List<String> historialAcciones() {
        return mesaPartes.historialAcciones();
    }

    @Override
    public String descripcionEstado(String nombreEstado) {
        return mesaPartes.descripcionEstado(nombreEstado);
    }

    @Override
    public String siguienteEstado(String nombreEstado) {
        return mesaPartes.siguienteEstado(nombreEstado);
    }

    @Override
    public String situacionEstado(String nombreEstado) {
        return mesaPartes.situacionEstado(nombreEstado);
    }

    @Override
    public String nombreMunicipio() {
        return mesaPartes.nombreMunicipio();
    }

    @Override
    public String probarConexion() {
        return mesaPartes.probarConexion();
    }

    @Override
    public void ejecutarDemostracionPatrones() {
        mesaPartes.ejecutarDemostracionPatrones();
    }

    @Override
    public void registrarCanalActividad(CanalBitacora canal) {
        mesaPartes.registrarCanalActividad(canal);
    }

    @Override
    public void registrarActividad(String mensaje) {
        mesaPartes.registrarActividad(mensaje);
    }
}
