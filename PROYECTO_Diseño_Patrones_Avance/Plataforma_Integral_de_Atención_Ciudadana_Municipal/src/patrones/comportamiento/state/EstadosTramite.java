package patrones.comportamiento.state;

import modelos.EstadosOficiales;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Patron State: registro polimórfico que resuelve instancias de {@link EstadoTramite}
 * a partir de los nombres oficiales permitidos sin cadenas condicionales extensas.
 */
public final class EstadosTramite {

    private static final Map<String, Supplier<EstadoTramite>> REGISTRO;

    static {
        Map<String, Supplier<EstadoTramite>> mapa = new LinkedHashMap<>();
        mapa.put(EstadosOficiales.EN_REVISION.toLowerCase(), EstadoEnRevision::new);
        mapa.put(EstadosOficiales.ATENDIDO.toLowerCase(), EstadoAtendido::new);
        mapa.put(EstadosOficiales.CERRADO.toLowerCase(), EstadoCerrado::new);
        REGISTRO = Collections.unmodifiableMap(mapa);
    }

    private EstadosTramite() {
    }

    /**
     * Devuelve la instancia concreta correspondiente al nombre oficial.
     *
     * @param nombre nombre oficial ("En Revision", "Atendido", "Cerrado")
     * @return estado concreto correspondiente
     * @throws IllegalArgumentException si el nombre es nulo o no oficial
     */
    public static EstadoTramite desdeNombre(String nombre) {
        if (nombre == null) {
            throw new IllegalArgumentException("El nombre del estado no puede ser null");
        }
        Supplier<EstadoTramite> proveedor = REGISTRO.get(nombre.trim().toLowerCase());
        if (proveedor == null) {
            throw new IllegalArgumentException("Estado no oficial: " + nombre
                    + ". Solo se permiten: En Revision, Atendido, Cerrado.");
        }
        return proveedor.get();
    }
}
