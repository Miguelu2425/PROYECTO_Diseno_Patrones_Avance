package repositorios;

/**
 * Utilidad de sanitización compartida para enmascarar credenciales en mensajes de error JDBC.
 */
public final class SanitizadorMensajes {

    private SanitizadorMensajes() {
    }

    /**
     * Extrae la primera línea de un mensaje técnico enmascarando usuarios y contraseñas.
     *
     * @param mensaje mensaje técnico original
     * @return primer renglón sanitizado
     */
    public static String extraerPrimerRenglonSeguro(String mensaje) {
        if (mensaje == null || mensaje.trim().isEmpty()) {
            return "Sin mensaje detallado";
        }
        String primerRenglon = mensaje.split("\\r?\\n")[0].trim();
        return sanitizarCredenciales(primerRenglon);
    }

    /**
     * Enmascara posibles menciones a usuario o contraseña dentro de una cadena técnica.
     *
     * @param texto texto de entrada
     * @return texto sanitizado
     */
    public static String sanitizarCredenciales(String texto) {
        if (texto == null) {
            return "null";
        }
        return texto
                .replaceAll("(?i)user\\s+'[^']*'", "user '***'")
                .replaceAll("(?i)password\\s*=\\s*[^;\\s]*", "password=***");
    }
}
