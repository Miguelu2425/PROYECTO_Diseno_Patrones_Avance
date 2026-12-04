package repositorios;

import modelos.Ciudadano;
import modelos.EstadosOficiales;
import modelos.Expediente;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio: implementación SQL Server que invoca los stored procedures
 * vía {@link ConexionSingleton}. No cierra la conexión compartida del Singleton.
 */
public class TramiteRepositorioSqlServer implements TramiteRepositorio {

    private static final int PARAM_DNI = 1;
    private static final int PARAM_NOMBRE = 2;
    private static final int PARAM_CORREO = 3;
    private static final int PARAM_TIPO_TRAMITE = 4;

    private static final int PARAM_CODIGO = 1;
    private static final int PARAM_ESTADO_NUEVO = 2;
    private static final int PARAM_FILTRO_DNI = 1;

    /** {@inheritDoc} */
    @Override
    public Expediente registrar(Ciudadano ciudadano, String tipoTramite) {
        Connection conn = obtenerConexion();
        try (CallableStatement cs = conn.prepareCall("{call dbo.sp_RegistrarTramite(?,?,?,?)}")) {
            cs.setString(PARAM_DNI, ciudadano.getDni());
            cs.setString(PARAM_NOMBRE, ciudadano.getNombre());
            cs.setString(PARAM_CORREO, ciudadano.getCorreo());
            cs.setString(PARAM_TIPO_TRAMITE, capitalizar(tipoTramite));
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return construirExpediente(rs);
                }
            }
            throw new RepositorioException("sp_RegistrarTramite no devolvio filas.");
        } catch (SQLException ex) {
            throw new RepositorioException("Error al registrar tramite: " + ex.getMessage(), ex);
        }
    }

    /** {@inheritDoc} */
    @Override
    public Expediente cambiarEstado(String codigo, String estadoNuevo) {
        validarEstado(estadoNuevo);
        Connection conn = obtenerConexion();
        try (CallableStatement cs = conn.prepareCall("{call dbo.sp_CambiarEstado(?,?)}")) {
            cs.setString(PARAM_CODIGO, codigo);
            cs.setString(PARAM_ESTADO_NUEVO, estadoNuevo);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return construirExpediente(rs);
                }
            }
            throw new RepositorioException("sp_CambiarEstado no devolvio filas para: " + codigo);
        } catch (SQLException ex) {
            throw new RepositorioException("Error al cambiar estado: " + ex.getMessage(), ex);
        }
    }

    /** {@inheritDoc} */
    @Override
    public Expediente buscarPorCodigo(String codigo) {
        Connection conn = obtenerConexion();
        try (CallableStatement cs = conn.prepareCall("{call dbo.sp_ObtenerTramite(?)}")) {
            cs.setString(PARAM_CODIGO, codigo);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return construirExpediente(rs);
                }
            }
            throw new RepositorioException("Expediente no encontrado: " + codigo);
        } catch (SQLException ex) {
            throw new RepositorioException("Error al buscar tramite: " + ex.getMessage(), ex);
        }
    }

    /** {@inheritDoc} */
    @Override
    public void eliminar(String codigo) {
        Connection conn = obtenerConexion();
        try (CallableStatement cs = conn.prepareCall("{call dbo.sp_EliminarTramite(?)}")) {
            cs.setString(PARAM_CODIGO, codigo);
            cs.execute();
        } catch (SQLException ex) {
            throw new RepositorioException("Error al eliminar tramite: " + ex.getMessage(), ex);
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<Expediente> listar(String dniOpcional) {
        Connection conn = obtenerConexion();
        List<Expediente> lista = new ArrayList<>();
        try (CallableStatement cs = conn.prepareCall("{call dbo.sp_ListarTramites(?)}")) {
            if (dniOpcional != null) {
                cs.setString(PARAM_FILTRO_DNI, dniOpcional);
            } else {
                cs.setNull(PARAM_FILTRO_DNI, Types.CHAR);
            }
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(construirExpediente(rs));
                }
            }
        } catch (SQLException ex) {
            throw new RepositorioException("Error al listar tramites: " + ex.getMessage(), ex);
        }
        return lista;
    }

    /** {@inheritDoc} */
    @Override
    public String descripcionOrigen() {
        return "conectado a SQL Server mediante ConexionSingleton";
    }

    /** {@inheritDoc} */
    @Override
    public String verificarConexion() {
        try {
            ConexionSingleton singleton = ConexionSingleton.getInstancia();
            singleton.getConexion();
            singleton.getConexion();
            return "BD conectada: " + descripcionOrigen() + " | " + singleton.getUltimoEvento();
        } catch (Exception ex) {
            return "Sin conexion: modo memoria";
        }
    }

    private Connection obtenerConexion() {
        try {
            return ConexionSingleton.getInstancia().getConexion();
        } catch (SQLException ex) {
            throw new RepositorioException(
                    "No se pudo obtener conexion Singleton: " + ex.getMessage(), ex);
        }
    }

    private Expediente construirExpediente(ResultSet rs) throws SQLException {
        String correo = null;
        try {
            correo = rs.getString("correo");
        } catch (SQLException ignored) {
        }

        return new Expediente.ExpedienteBuilder()
                .setCodigo(rs.getString("codigo"))
                .setEstado(rs.getString("estado"))
                .setTipoDocumento(rs.getString("tipo_tramite"))
                .setDni(rs.getString("dni"))
                .setNombreCiudadano(rs.getString("ciudadano"))
                .setCorreo(correo)
                .setFechaRegistro(rs.getString("fecha_registro"))
                .build();
    }

    private void validarEstado(String estado) {
        try {
            EstadosOficiales.validarEstadoOficial(estado);
        } catch (IllegalArgumentException ex) {
            throw new RepositorioException(ex.getMessage(), ex);
        }
    }

    private String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) {
            return texto;
        }
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1).toLowerCase();
    }
}
