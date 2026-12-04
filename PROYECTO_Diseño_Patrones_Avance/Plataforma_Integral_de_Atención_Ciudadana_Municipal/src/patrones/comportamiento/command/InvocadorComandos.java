package patrones.comportamiento.command;

import modelos.BitacoraPlataforma;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Patrón Command (Invocador): gestiona la ejecución y la pila de operaciones reversibles.
 * Desacoplado de comandos concretos mediante {@link Comando} y {@link ComandoReversible}.
 * GRASP Fabricación Pura.
 */
public class InvocadorComandos {

    private static final int LIMITE_PILA = 20;
    private final Deque<ComandoReversible> pilaDeshacer = new ArrayDeque<>();
    private final BitacoraPlataforma bitacora;

    public InvocadorComandos() {
        this(null);
    }

    public InvocadorComandos(BitacoraPlataforma bitacora) {
        this.bitacora = bitacora;
    }

    /**
     * Ejecuta el comando y, si implementa {@link ComandoReversible} con efecto reversible,
     * lo registra en la pila de deshacer.
     *
     * @param comando comando a ejecutar
     */
    public synchronized void ejecutar(Comando comando) {
        if (comando == null) {
            return;
        }

        comando.ejecutar();
        registrarBitacora("[Command] Ejecutado: " + comando.getDescripcion());

        if (!(comando instanceof ComandoReversible)) {
            return;
        }
        ComandoReversible reversible = (ComandoReversible) comando;
        if (!reversible.esDeshacible()) {
            return;
        }

        if (pilaDeshacer.size() >= LIMITE_PILA) {
            pilaDeshacer.removeLast();
        }
        pilaDeshacer.push(reversible);
    }

    /**
     * Desapila y revierte la última acción ejecutada. Si falla, la reapila para mantener consistencia.
     *
     * @return descripción del comando revertido o {@code null} si la pila está vacía
     */
    public synchronized String deshacerUltimo() {
        if (pilaDeshacer.isEmpty()) {
            registrarBitacora("[Command] No hay acciones para deshacer");
            return null;
        }

        ComandoReversible comando = pilaDeshacer.pop();
        try {
            comando.deshacer();
            String descripcion = comando.getDescripcion();
            registrarBitacora("[Command] Deshecho: " + descripcion);
            return descripcion;
        } catch (RuntimeException ex) {
            pilaDeshacer.push(comando);
            throw ex;
        }
    }

    public synchronized boolean hayAccionesParaDeshacer() {
        return !pilaDeshacer.isEmpty();
    }

    public synchronized String descripcionUltimaAccion() {
        return pilaDeshacer.isEmpty() ? null : pilaDeshacer.peek().getDescripcion();
    }

    public synchronized List<String> historial() {
        List<String> lista = new ArrayList<>();
        for (ComandoReversible c : pilaDeshacer) {
            lista.add(c.getDescripcion());
        }
        return lista;
    }

    private void registrarBitacora(String mensaje) {
        if (bitacora != null) {
            bitacora.publicar(mensaje);
        }
    }
}
