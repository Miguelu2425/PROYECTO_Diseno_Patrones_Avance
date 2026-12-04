package patrones.estructurales.facade;

import modelos.BitacoraPlataforma;
import modelos.Ciudadano;
import modelos.EstadosOficiales;
import modelos.Expediente;
import patrones.creacionales.abstractfactory.FabricaAtencion;
import patrones.creacionales.abstractfactory.FabricaReclamo;
import patrones.creacionales.abstractfactory.FabricaSolicitud;
import patrones.creacionales.factory.TramiteFactory;
import patrones.creacionales.prototype.EncuestaSatisfaccion;
import patrones.creacionales.singleton.ConfiguracionPlataforma;
import patrones.estructurales.adapter.AdaptadorSistemaAntiguo;
import patrones.estructurales.adapter.RegistroQuejaAntigua;
import patrones.estructurales.adapter.SistemaAntiguoQuejas;
import patrones.estructurales.bridge.AlertaCiudadano;
import patrones.estructurales.bridge.CanalCorreo;
import patrones.estructurales.bridge.CanalSMS;
import patrones.estructurales.composite.GrupoTramites;
import patrones.estructurales.decorator.Notificador;
import patrones.estructurales.decorator.NotificadorBase;
import patrones.estructurales.decorator.NotificadorSMS;
import patrones.estructurales.proxy.TramiteProxy;

/**
 * Servicio interno de demostración técnica de patrones para la capa de aplicación/vista
 * sin que la capa Vista dependa del paquete {@code pruebas}.
 */
public class DemostradorPatronesServicio {

    public void ejecutar(BitacoraPlataforma bitacora, ServicioMesaPartes servicio) {
        bitacora.publicar("=== INICIANDO DEMOSTRACION DE PATRONES DE DISENO ===");
        bitacora.publicar("[Singleton] Municipio: "
                + ConfiguracionPlataforma.getInstancia().getNombreMunicipio());

        EncuestaSatisfaccion prototipo = new EncuestaSatisfaccion();
        EncuestaSatisfaccion clon = prototipo.clone();
        clon.enviarEncuesta();
        bitacora.publicar("[Prototype] Encuesta clonada y despachada");

        TramiteFactory.crearTramite("reclamo").procesar();
        bitacora.publicar("[Factory] Producto creado para reclamo");

        FabricaAtencion fabricaSolicitud = new FabricaSolicitud();
        fabricaSolicitud.crearTramite().procesar();
        fabricaSolicitud.crearEncuesta().enviarEncuesta();
        FabricaAtencion fabricaReclamo = new FabricaReclamo();
        fabricaReclamo.crearTramite().procesar();
        bitacora.publicar("[Abstract Factory] Familias de Solicitud y Reclamo ejecutadas");

        Expediente demoExp = new Expediente.ExpedienteBuilder()
                .setCodigo("EXP-DEMO")
                .setEstado(EstadosOficiales.EN_REVISION)
                .setTipoDocumento("solicitud")
                .build();
        bitacora.publicar("[Builder] " + demoExp.resumenTexto());

        RegistroQuejaAntigua regDemo = new RegistroQuejaAntigua(
                "LEG-DEMO", "74859612", "Ciudadano Demo", "demo@example.com", "Queja de demostracion");
        AdaptadorSistemaAntiguo adaptador = new AdaptadorSistemaAntiguo(regDemo, new SistemaAntiguoQuejas());
        adaptador.procesar();
        bitacora.publicar("[Adapter] Registro heredado traducido: " + regDemo.getId());

        GrupoTramites grupo = new GrupoTramites();
        grupo.agregarTramite(TramiteFactory.crearTramite("solicitud"));
        grupo.procesar();
        bitacora.publicar("[Composite] Grupo de tramites procesado");

        Notificador notificador = new NotificadorSMS(new NotificadorBase());
        notificador.enviar("Demostración Decorator");
        bitacora.publicar("[Decorator] NotificadorBase decorado con NotificadorSMS");

        Ciudadano demoCiudadano = new Ciudadano("74859612", "Ciudadano Demo", "demo@example.com");
        new TramiteProxy(demoCiudadano, "reclamo", bitacora).procesar();

        new AlertaCiudadano(new CanalCorreo()).enviar("Demostración Bridge");
        new AlertaCiudadano(new CanalSMS()).enviar("Demostración Bridge");
        bitacora.publicar("[Bridge] Alertas enviadas por CanalCorreo y CanalSMS");

        bitacora.publicar("[Persistencia / Singleton] " + servicio.probarConexion());
        bitacora.publicar("=== DEMOSTRACION DE PATRONES FINALIZADA ===");
    }
}
