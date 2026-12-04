package patrones.estructurales.proxy;

import modelos.Ciudadano;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Patrón Proxy / GRASP Fabricación Pura:
 * Valida integralmente las reglas de formato, consistencia y permisos
 * de una solicitud de trámite ciudadano antes de autorizar su procesamiento.
 */
public final class ValidadorSolicitud {

    public static final int LONGITUD_DNI = 8;
    public static final int LONGITUD_MIN_NOMBRE = 3;
    public static final int LONGITUD_MAX_NOMBRE = 120;
    public static final int LONGITUD_MAX_CORREO = 120;

    private static final Pattern PATRON_DNI_NUMERICO = Pattern.compile("^\\d{8}$");
    private static final Pattern PATRON_NOMBRE_VALIDO = Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ' -]{3,}$");
    private static final Pattern PATRON_CORREO_VALIDO = Pattern.compile("^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");

    private ValidadorSolicitud() {
    }

    /**
     * Evalúa las reglas de negocio sobre el ciudadano y el tipo de trámite solicitado.
     *
     * @param c           ciudadano solicitante
     * @param tipoTramite tipo de trámite ("reclamo" o "solicitud")
     * @return lista de motivos de rechazo (vacía si la solicitud es válida)
     */
    public static List<String> validar(Ciudadano c, String tipoTramite) {
        List<String> motivos = new ArrayList<>();
        if (c == null) {
            motivos.add("El ciudadano no puede ser nulo.");
            return motivos;
        }

        validarDni(c.getDni(), motivos);
        validarNombre(c.getNombre(), motivos);
        validarCorreo(c.getCorreo(), motivos);
        validarTipoTramite(tipoTramite, motivos);
        return motivos;
    }

    private static void validarDni(String dniRaw, List<String> motivos) {
        String dni = dniRaw != null ? dniRaw.trim() : "";
        if (!PATRON_DNI_NUMERICO.matcher(dni).matches()) {
            motivos.add("El DNI debe contener exactamente " + LONGITUD_DNI + " dígitos numéricos.");
            return;
        }
        if (todosDigitosIguales(dni)) {
            motivos.add("DNI no permitido");
        }
    }

    private static boolean todosDigitosIguales(String dni) {
        char primero = dni.charAt(0);
        for (int i = 1; i < dni.length(); i++) {
            if (dni.charAt(i) != primero) {
                return false;
            }
        }
        return true;
    }

    private static void validarNombre(String nombreRaw, List<String> motivos) {
        String nombre = nombreRaw != null ? nombreRaw.trim() : "";
        if (nombre.length() < LONGITUD_MIN_NOMBRE
                || nombre.length() > LONGITUD_MAX_NOMBRE
                || !PATRON_NOMBRE_VALIDO.matcher(nombre).matches()) {
            motivos.add("El nombre debe contener entre " + LONGITUD_MIN_NOMBRE
                    + " y " + LONGITUD_MAX_NOMBRE + " caracteres y solo letras válidas.");
        }
    }

    private static void validarCorreo(String correoRaw, List<String> motivos) {
        String correo = correoRaw != null ? correoRaw.trim() : "";
        if (correo.isEmpty() || correo.length() > LONGITUD_MAX_CORREO || !PATRON_CORREO_VALIDO.matcher(correo).matches()) {
            motivos.add("El correo electrónico no tiene un formato válido o excede "
                    + LONGITUD_MAX_CORREO + " caracteres.");
        }
    }

    private static void validarTipoTramite(String tipoTramite, List<String> motivos) {
        if (tipoTramite == null || (!tipoTramite.equalsIgnoreCase("reclamo")
                && !tipoTramite.equalsIgnoreCase("solicitud"))) {
            motivos.add("Tipo de trámite desconocido: " + tipoTramite);
        }
    }
}
