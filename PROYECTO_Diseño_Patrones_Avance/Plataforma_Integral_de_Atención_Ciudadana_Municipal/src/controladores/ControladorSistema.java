package controladores;

/**
 * SOLID (ISP): interfaz segregada para información institucional y estado de conexión.
 */
public interface ControladorSistema {

    String nombreMunicipio();

    String estadoConexion();

    String probarConexion();
}
