package repositorios;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Repositorio: factoría estática que selecciona SQL Server o memoria
 * según disponibilidad de la base de datos.
 */
public final class RepositorioFactory {

    private static final int TIMEOUT_VALIDACION_SEGUNDOS = 2;

    private RepositorioFactory() {
    }

    /**
     * Devuelve {@link TramiteRepositorioSqlServer} si {@link ConexionSingleton} dispone
     * de una conexión válida; de lo contrario conmuta a {@link TramiteRepositorioMemoria}
     * conservando el motivo técnico sanitizado.
     *
     * @return repositorio activo según disponibilidad de la BD
     */
    public static TramiteRepositorio crear() {
        try {
            Connection conn = ConexionSingleton.getInstancia().getConexion();
            if (conn != null && conn.isValid(TIMEOUT_VALIDACION_SEGUNDOS)) {
                return new TramiteRepositorioSqlServer();
            }
            return new TramiteRepositorioMemoria("Conexion nula o invalida");
        } catch (SQLException ex) {
            String motivo = ex.getClass().getName() + ": "
                    + SanitizadorMensajes.extraerPrimerRenglonSeguro(ex.getMessage());
            return new TramiteRepositorioMemoria(motivo);
        } catch (Exception ex) {
            String motivo = ex.getClass().getName() + ": "
                    + SanitizadorMensajes.extraerPrimerRenglonSeguro(ex.getMessage());
            return new TramiteRepositorioMemoria(motivo);
        }
    }
}
