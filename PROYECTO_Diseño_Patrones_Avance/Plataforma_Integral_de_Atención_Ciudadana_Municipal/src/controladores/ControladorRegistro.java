package controladores;

import modelos.Expediente;

/**
 * SOLID (ISP): interfaz segregada para la vista de registro de trámites.
 */
public interface ControladorRegistro {

    Expediente atenderCiudadano(String dni, String nombre, String correo, String tramite);
}
