package repositorios;

/**
 * SOLID (ISP): interfaz segregada para consultar metadatos de origen y estado de conexión.
 */
public interface InfoOrigenRepositorio {

    /**
     * Describe el origen de persistencia activo.
     *
     * @return descripción legible del almacenamiento activo
     */
    String descripcionOrigen();

    /**
     * Verifica el estado de conexión con la fuente de datos (ej. Singleton SQL Server)
     * y retorna las trazas obtenidas sin exponer credenciales.
     *
     * @return resultado legible de la verificación de conexión
     */
    String verificarConexion();
}
