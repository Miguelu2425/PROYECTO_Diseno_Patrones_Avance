package modelos;

/**
 * Contrato mínimo (SOLID ISP) para los receptores de mensajes de bitácora y trazas del sistema.
 */
public interface CanalBitacora {

    /**
     * Registra un mensaje informativo o traza de ejecución de patrón.
     *
     * @param mensaje texto de traza a emitir
     */
    void registrar(String mensaje);
}
