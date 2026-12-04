package patrones.estructurales.proxy;

import modelos.BitacoraPlataforma;
import modelos.Ciudadano;
import modelos.SolicitudRechazadaException;
import patrones.creacionales.factory.TramiteFactory;
import patrones.creacionales.productos.Tramite;

import java.util.List;

/**
 * Patrón Proxy: controla el acceso y validación de la solicitud antes de crear
 * de forma perezosa el trámite real.
 */
public class TramiteProxy implements Tramite {

    private final Ciudadano ciudadano;
    private final String tipoTramite;
    private final BitacoraPlataforma bitacora;
    private Tramite tramiteReal;

    public TramiteProxy(Ciudadano ciudadano, String tipoTramite) {
        this(ciudadano, tipoTramite, null);
    }

    public TramiteProxy(Ciudadano ciudadano, String tipoTramite, BitacoraPlataforma bitacora) {
        this.ciudadano = ciudadano;
        this.tipoTramite = tipoTramite;
        this.bitacora = bitacora;
    }

    @Override
    public void procesar() {
        String dni = ciudadano != null && ciudadano.getDni() != null ? ciudadano.getDni() : "desconocido";
        registrar("[Proxy] Validando solicitud del DNI " + dni + "...");

        List<String> motivos = ValidadorSolicitud.validar(ciudadano, tipoTramite);
        if (!motivos.isEmpty()) {
            registrar("[Proxy] Acceso denegado: " + String.join(", ", motivos));
            throw new SolicitudRechazadaException(motivos);
        }

        registrar("[Proxy] Acceso concedido");
        if (tramiteReal == null) {
            tramiteReal = TramiteFactory.crearTramite(tipoTramite);
        }
        tramiteReal.procesar();
    }

    private void registrar(String mensaje) {
        if (bitacora != null) {
            bitacora.publicar(mensaje);
        }
    }
}
