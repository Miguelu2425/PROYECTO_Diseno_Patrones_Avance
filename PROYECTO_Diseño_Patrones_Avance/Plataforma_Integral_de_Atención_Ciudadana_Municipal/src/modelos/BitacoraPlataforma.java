package modelos;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * GRASP Fabricación Pura / Patrón Observer aplicado a trazas:
 * Centraliza la emisión estructurada de actividad hacia consola o interfaz Swing
 * sin secuestrar System.out mediante System.setOut.
 */
public class BitacoraPlataforma {

    private final List<CanalBitacora> canales = new CopyOnWriteArrayList<>();

    /**
     * Suscribe un canal receptor de trazas si no está registrado aún.
     *
     * @param canal receptor de actividad
     */
    public void suscribir(CanalBitacora canal) {
        if (canal != null && !canales.contains(canal)) {
            canales.add(canal);
        }
    }

    /**
     * Cancela la suscripción de un canal receptor.
     *
     * @param canal receptor a remover
     */
    public void desuscribir(CanalBitacora canal) {
        if (canal != null) {
            canales.remove(canal);
        }
    }

    /**
     * Publica un mensaje hacia todos los canales suscritos protegiendo el flujo ante fallos individuales.
     *
     * @param mensaje texto de actividad
     */
    public void publicar(String mensaje) {
        if (mensaje == null) {
            return;
        }
        for (CanalBitacora canal : canales) {
            try {
                canal.registrar(mensaje);
            } catch (RuntimeException ignored) {
                // Un fallo en un canal secundario no interrumpe la operación del dominio
            }
        }
    }
}
