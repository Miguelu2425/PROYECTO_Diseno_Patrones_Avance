package repositorios;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Patrón Singleton (Creacional) ubicado en la capa de Persistencia:
 * Centraliza la única conexión reutilizable con Microsoft SQL Server.
 * Implementa double-checked locking con campo volatile para seguridad multihilo.
 */
public final class ConexionSingleton {

    private static final String ARCHIVO_CONFIG = "config.properties";
    private static final int MAX_NIVELES_PADRE_CONFIG = 3;

    private static volatile ConexionSingleton instancia;
    private Connection conexion;

    private final Properties archivo = new Properties();
    private Path rutaConfigEncontrada;
    private final List<Path> rutasProbadas = new ArrayList<>();
    private String ultimoEvento = "Singleton inicializado";

    private final String url;
    private final String usuario;
    private final String clave;

    private ConexionSingleton() {
        cargarArchivo();

        String servidor   = obtenerConfiguracion("DB_SERVER", "localhost");
        String puerto     = obtenerConfiguracion("DB_PORT",   "1433");
        String baseDatos  = obtenerConfiguracion("DB_NAME",   "Municipalidad");
        String encrypt    = obtenerConfiguracion("DB_ENCRYPT", "true");
        String trustCert  = obtenerConfiguracion("DB_TRUST_SERVER_CERTIFICATE", "true");

        this.url = "jdbc:sqlserver://" + servidor + ":" + puerto
                + ";databaseName=" + baseDatos
                + ";encrypt=" + encrypt
                + ";trustServerCertificate=" + trustCert
                + ";loginTimeout=5";

        this.usuario = obtenerConfiguracion("DB_USER",     "");
        this.clave   = obtenerConfiguracion("DB_PASSWORD", "");
    }

    /**
     * Devuelve la única instancia de ConexionSingleton de forma segura entre hilos.
     *
     * @return instancia única de conexión
     */
    public static ConexionSingleton getInstancia() {
        if (instancia == null) {
            synchronized (ConexionSingleton.class) {
                if (instancia == null) {
                    instancia = new ConexionSingleton();
                    instancia.ultimoEvento = "Singleton: creando la unica instancia de conexion";
                }
            }
        }
        return instancia;
    }

    /**
     * Abre la conexión una sola vez y reutiliza una conexión activa existente.
     *
     * @return conexión JDBC a SQL Server
     * @throws SQLException si faltan credenciales o SQL Server no está disponible
     */
    public synchronized Connection getConexion() throws SQLException {
        validarCredenciales();

        if (conexion == null || conexion.isClosed()) {
            conexion = DriverManager.getConnection(url, usuario, clave);
            ultimoEvento = "Singleton: creando la unica instancia de conexion activa";
        } else {
            ultimoEvento = "Singleton: reutilizando la conexion existente";
        }
        return conexion;
    }

    /**
     * Cierra de forma controlada la conexión compartida al finalizar el ciclo de la aplicación.
     *
     * @throws SQLException si ocurre un error JDBC al cerrar
     */
    public synchronized void cerrarConexion() throws SQLException {
        if (conexion != null && !conexion.isClosed()) {
            conexion.close();
            ultimoEvento = "Singleton: conexion cerrada ordenadamente";
        }
    }

    private void cargarArchivo() {
        Path actual = Paths.get("").toAbsolutePath();
        Path dir = actual;
        for (int i = 0; i <= MAX_NIVELES_PADRE_CONFIG && dir != null; i++) {
            Path candidata = dir.resolve(ARCHIVO_CONFIG);
            rutasProbadas.add(candidata);
            if (Files.exists(candidata)) {
                rutaConfigEncontrada = candidata;
                break;
            }
            dir = dir.getParent();
        }

        if (rutaConfigEncontrada != null) {
            try (Reader lector = new InputStreamReader(
                    Files.newInputStream(rutaConfigEncontrada), StandardCharsets.UTF_8)) {
                archivo.load(lector);
                ultimoEvento = "Singleton: config.properties encontrado en: "
                        + rutaConfigEncontrada.toAbsolutePath();
            } catch (IOException e) {
                ultimoEvento = "No se pudo leer " + rutaConfigEncontrada + ": " + e.getMessage();
            }
        }
    }

    /**
     * Busca un parámetro en el orden: propiedad del sistema, variable de entorno,
     * config.properties y valor predeterminado.
     */
    public String obtenerConfiguracion(String nombre, String valorPorDefecto) {
        String valor = System.getProperty(nombre);
        if (valor == null || valor.trim().isEmpty()) {
            valor = System.getenv(nombre);
        }
        if (valor == null || valor.trim().isEmpty()) {
            valor = archivo.getProperty(nombre);
        }
        if (valor == null || valor.trim().isEmpty()) {
            return valorPorDefecto;
        }
        return valor.trim();
    }

    public String getUrlSinCredenciales() {
        return url;
    }

    public Path getRutaConfigEncontrada() {
        return rutaConfigEncontrada;
    }

    public List<Path> getRutasProbadas() {
        return new ArrayList<>(rutasProbadas);
    }

    public synchronized String getUltimoEvento() {
        return ultimoEvento;
    }

    public boolean isUserDefinido() {
        return !usuario.isEmpty();
    }

    public boolean isPasswordDefinido() {
        return !clave.isEmpty();
    }

    private void validarCredenciales() throws SQLException {
        if (usuario.isEmpty() || clave.isEmpty()) {
            throw new SQLException(
                    "Configure DB_USER y DB_PASSWORD en config.properties "
                            + "o como variables de entorno.");
        }
    }
}
