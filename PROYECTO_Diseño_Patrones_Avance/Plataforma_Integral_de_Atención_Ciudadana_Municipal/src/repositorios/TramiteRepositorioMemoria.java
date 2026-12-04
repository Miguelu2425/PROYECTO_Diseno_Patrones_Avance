package repositorios;

import modelos.Ciudadano;
import modelos.EstadosOficiales;
import modelos.Expediente;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Repositorio: implementación en memoria para contingencia cuando SQL Server no está disponible
 * y para ejecución aislada de pruebas automatizadas.
 * Builder: usa {@link Expediente.ExpedienteBuilder}.
 */
public class TramiteRepositorioMemoria implements TramiteRepositorio {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final List<Expediente> almacen = new ArrayList<>();
    private final AtomicInteger secuencia = new AtomicInteger(0);
    private final String motivoContingencia;

    public TramiteRepositorioMemoria() {
        this(null);
    }

    public TramiteRepositorioMemoria(String motivoContingencia) {
        this.motivoContingencia = motivoContingencia;
    }

    /** {@inheritDoc} */
    @Override
    public synchronized Expediente registrar(Ciudadano ciudadano, String tipoTramite) {
        int seq = secuencia.incrementAndGet();
        String anio = String.valueOf(LocalDateTime.now().getYear());
        String codigo = "EXP-" + anio + "-" + String.format("%04d", seq);
        String fecha = LocalDateTime.now().format(FMT);

        Expediente exp = new Expediente.ExpedienteBuilder()
                .setCodigo(codigo)
                .setEstado(EstadosOficiales.EN_REVISION)
                .setTipoDocumento(tipoTramite)
                .setDni(ciudadano.getDni())
                .setNombreCiudadano(ciudadano.getNombre())
                .setCorreo(ciudadano.getCorreo())
                .setFechaRegistro(fecha)
                .build();
        almacen.add(exp);
        return exp;
    }

    /** {@inheritDoc} */
    @Override
    public synchronized Expediente cambiarEstado(String codigo, String estadoNuevo) {
        validarEstado(estadoNuevo);

        for (int i = 0; i < almacen.size(); i++) {
            Expediente actual = almacen.get(i);
            if (actual.getCodigo().equals(codigo)) {
                Expediente actualizado = new Expediente.ExpedienteBuilder()
                        .setCodigo(actual.getCodigo())
                        .setEstado(estadoNuevo)
                        .setTipoDocumento(actual.getTipoDocumento())
                        .setDni(actual.getDni())
                        .setNombreCiudadano(actual.getNombreCiudadano())
                        .setCorreo(actual.getCorreo())
                        .setFechaRegistro(actual.getFechaRegistro())
                        .build();
                almacen.set(i, actualizado);
                return actualizado;
            }
        }
        throw new RepositorioException("Expediente no encontrado: " + codigo);
    }

    /** {@inheritDoc} */
    @Override
    public synchronized Expediente buscarPorCodigo(String codigo) {
        for (Expediente exp : almacen) {
            if (exp.getCodigo().equals(codigo)) {
                return exp;
            }
        }
        throw new RepositorioException("Expediente no encontrado: " + codigo);
    }

    /** {@inheritDoc} */
    @Override
    public synchronized void eliminar(String codigo) {
        for (int i = 0; i < almacen.size(); i++) {
            Expediente exp = almacen.get(i);
            if (exp.getCodigo().equals(codigo)) {
                if (!EstadosOficiales.EN_REVISION.equals(exp.getEstado())) {
                    throw new RepositorioException(
                            "Solo se puede deshacer el registro de un tramite En Revision");
                }
                almacen.remove(i);
                return;
            }
        }
        throw new RepositorioException("Expediente no encontrado: " + codigo);
    }

    /** {@inheritDoc} */
    @Override
    public synchronized List<Expediente> listar(String dniOpcional) {
        List<Expediente> resultado = new ArrayList<>();
        for (Expediente exp : almacen) {
            if (dniOpcional == null || dniOpcional.equals(exp.getDni())) {
                resultado.add(exp);
            }
        }
        resultado.sort(Comparator
                .comparing(Expediente::getFechaRegistro, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(Expediente::getCodigo, Comparator.reverseOrder()));
        return resultado;
    }

    /** {@inheritDoc} */
    @Override
    public String descripcionOrigen() {
        return "modo memoria (sin conexion)";
    }

    /** {@inheritDoc} */
    @Override
    public String verificarConexion() {
        try {
            ConexionSingleton singleton = ConexionSingleton.getInstancia();
            Connection conn = singleton.getConexion();
            singleton.getConexion();
            if (conn != null && !conn.isClosed()) {
                return "BD conectada: " + descripcionOrigen() + " | " + singleton.getUltimoEvento();
            }
        } catch (Exception ignored) {
        }
        return "Sin conexion: modo memoria";
    }

    public String getMotivoContingencia() {
        return motivoContingencia;
    }

    private void validarEstado(String estado) {
        try {
            EstadosOficiales.validarEstadoOficial(estado);
        } catch (IllegalArgumentException ex) {
            throw new RepositorioException(ex.getMessage(), ex);
        }
    }
}
