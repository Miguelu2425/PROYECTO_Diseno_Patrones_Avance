package patrones.comportamiento.memento;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Patrón Memento (Caretaker): administra la pila de instantáneas opacas ({@link InstantaneaEstado})
 * por código de expediente, con límite de capacidad por expediente.
 * GRASP Fabricación Pura.
 */
public class HistorialMementos {

    private static final int LIMITE_POR_EXPEDIENTE = 20;
    private final Map<String, Deque<InstantaneaEstado>> historial = new HashMap<>();

    public synchronized void guardar(InstantaneaEstado memento) {
        if (memento == null || memento.getCodigo() == null) {
            return;
        }
        Deque<InstantaneaEstado> pila = historial.computeIfAbsent(
                memento.getCodigo(), k -> new ArrayDeque<>()
        );
        if (pila.size() >= LIMITE_POR_EXPEDIENTE) {
            pila.removeLast();
        }
        pila.push(memento);
    }

    public synchronized InstantaneaEstado recuperar(String codigo) {
        if (codigo == null) {
            return null;
        }
        Deque<InstantaneaEstado> pila = historial.get(codigo);
        if (pila == null || pila.isEmpty()) {
            return null;
        }
        return pila.pop();
    }

    public synchronized boolean hayMemento(String codigo) {
        if (codigo == null) {
            return false;
        }
        Deque<InstantaneaEstado> pila = historial.get(codigo);
        return pila != null && !pila.isEmpty();
    }

    public synchronized void limpiar(String codigo) {
        if (codigo != null) {
            historial.remove(codigo);
        }
    }
}
