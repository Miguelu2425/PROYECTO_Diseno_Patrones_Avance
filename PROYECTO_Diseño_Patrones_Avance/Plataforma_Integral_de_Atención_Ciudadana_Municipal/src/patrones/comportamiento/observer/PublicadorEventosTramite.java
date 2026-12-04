package patrones.comportamiento.observer;

import modelos.BitacoraPlataforma;
import modelos.CambioEstado;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Patrón Observer (Sujeto / Publicador centralizado):
 * Elimina la duplicación de bucles de notificación entre comandos, fachada y seguimiento.
 */
public class PublicadorEventosTramite {

    private final List<ObservadorTramite> observadores = new ArrayList<>();
    private final BitacoraPlataforma bitacora;

    public PublicadorEventosTramite() {
        this(null);
    }

    public PublicadorEventosTramite(BitacoraPlataforma bitacora) {
        this.bitacora = bitacora;
    }

    public synchronized void agregarObservador(ObservadorTramite observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public synchronized void agregarTodos(Collection<ObservadorTramite> lista) {
        if (lista == null) {
            return;
        }
        for (ObservadorTramite obs : lista) {
            agregarObservador(obs);
        }
    }

    public synchronized List<ObservadorTramite> obtenerObservadores() {
        return new ArrayList<>(observadores);
    }

    /**
     * Despacha un evento {@link CambioEstado} a todos los observadores suscritos
     * aislando fallos individuales.
     *
     * @param cambio evento de dominio a notificar
     */
    public void notificar(CambioEstado cambio) {
        if (cambio == null) {
            return;
        }
        List<ObservadorTramite> copia;
        synchronized (this) {
            copia = new ArrayList<>(observadores);
        }
        for (ObservadorTramite obs : copia) {
            try {
                obs.actualizar(cambio);
            } catch (Exception ex) {
                if (bitacora != null) {
                    bitacora.publicar("Advertencia: observador fallo: " + ex.getMessage());
                }
            }
        }
    }
}
