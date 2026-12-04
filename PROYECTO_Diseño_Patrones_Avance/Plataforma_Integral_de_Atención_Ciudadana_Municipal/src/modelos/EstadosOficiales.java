package modelos;

/**
 * Catálogo centralizado de los estados oficiales del trámite municipal.
 * Evita cadenas mágicas y duplicación de validaciones entre Modelo, State y Persistencia.
 */
public final class EstadosOficiales {

    public static final String EN_REVISION = "En Revision";
    public static final String ATENDIDO = "Atendido";
    public static final String CERRADO = "Cerrado";

    private EstadosOficiales() {
        // Clase utilitaria de constantes y validaciones oficiales
    }

    /**
     * Valida que el estado provisto corresponda a uno de los tres estados oficiales.
     *
     * @param estado nombre del estado a validar
     * @return true si es un estado oficial válido
     */
    public static boolean esEstadoValido(String estado) {
        return EN_REVISION.equals(estado) || ATENDIDO.equals(estado) || CERRADO.equals(estado);
    }

    /**
     * Valida que el estado pertenezca a los estados oficiales, lanzando excepción en caso contrario.
     *
     * @param estado nombre del estado a verificar
     * @throws IllegalArgumentException si el estado es nulo o no oficial
     */
    public static void validarEstadoOficial(String estado) {
        if (!esEstadoValido(estado)) {
            throw new IllegalArgumentException("Estado no valido: " + estado
                    + ". Solo se permiten los estados oficiales: "
                    + EN_REVISION + ", " + ATENDIDO + ", " + CERRADO + ".");
        }
    }
}
