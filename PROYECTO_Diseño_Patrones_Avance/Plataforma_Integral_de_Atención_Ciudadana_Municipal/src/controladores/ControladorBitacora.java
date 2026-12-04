package controladores;

import modelos.CanalBitacora;

/**
 * SOLID (ISP): interfaz segregada para suscribir receptores de actividad y registrar trazas de UI.
 */
public interface ControladorBitacora {

    void registrarCanalActividad(CanalBitacora canal);

    void registrarActividad(String mensaje);
}
