package modelos;

/**
 * Entidad de dominio que implementa el Patrón Builder (Creacional):
 * Representa un expediente administrativo municipal inmutable construido paso a paso.
 * GRASP: Experto en Información - conoce y mantiene todos los datos intrínsecos del expediente.
 * SOLID: S (Responsabilidad Única) - encapsula el estado inmutable sin lógica de E/S ni consola.
 */
public class Expediente {

    private final String codigo;
    private final String estado;
    private final String tipoDocumento;
    private final String dni;
    private final String nombreCiudadano;
    private final String correo;
    private final String fechaRegistro;

    /**
     * Builder: construye el producto final inmutable usando los valores acumulados.
     */
    private Expediente(ExpedienteBuilder builder) {
        this.codigo = builder.codigo;
        this.estado = builder.estado;
        this.tipoDocumento = builder.tipoDocumento;
        this.dni = builder.dni;
        this.nombreCiudadano = builder.nombreCiudadano;
        this.correo = builder.correo;
        this.fechaRegistro = builder.fechaRegistro;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getEstado() {
        return estado;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public String getDni() {
        return dni;
    }

    public String getNombreCiudadano() {
        return nombreCiudadano;
    }

    public String getCorreo() {
        return correo;
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    /**
     * Genera una representación textual resumida del expediente para trazas o bitácora.
     *
     * @return resumen legible del expediente
     */
    public String resumenTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append("Expediente: ").append(codigo).append(" | Estado: ").append(estado);
        if (tipoDocumento != null) {
            sb.append(" | Tipo: ").append(tipoDocumento);
        }
        if (dni != null) {
            sb.append(" | DNI: ").append(dni);
        }
        if (nombreCiudadano != null) {
            sb.append(" | Ciudadano: ").append(nombreCiudadano);
        }
        return sb.toString();
    }

    /**
     * Patrón Builder / GRASP: Creador:
     * Constructor estático interno encargado de ensamblar progresivamente la entidad Expediente
     * validando sus invariantes mínimos antes de instanciarla.
     */
    public static class ExpedienteBuilder {

        private String codigo;
        private String estado;
        private String tipoDocumento;
        private String dni;
        private String nombreCiudadano;
        private String correo;
        private String fechaRegistro;

        public ExpedienteBuilder setCodigo(String codigo) {
            this.codigo = codigo;
            return this;
        }

        public ExpedienteBuilder setEstado(String estado) {
            this.estado = estado;
            return this;
        }

        public ExpedienteBuilder setTipoDocumento(String tipoDocumento) {
            this.tipoDocumento = tipoDocumento;
            return this;
        }

        public ExpedienteBuilder setDni(String dni) {
            this.dni = dni;
            return this;
        }

        public ExpedienteBuilder setNombreCiudadano(String nombreCiudadano) {
            this.nombreCiudadano = nombreCiudadano;
            return this;
        }

        public ExpedienteBuilder setCorreo(String correo) {
            this.correo = correo;
            return this;
        }

        public ExpedienteBuilder setFechaRegistro(String fechaRegistro) {
            this.fechaRegistro = fechaRegistro;
            return this;
        }

        /**
         * Valida los atributos obligatorios mínimos y construye un Expediente inmutable.
         *
         * @return instancia construida de Expediente
         * @throws IllegalStateException si falta código o estado válido
         */
        public Expediente build() {
            if (codigo == null || codigo.trim().isEmpty()) {
                throw new IllegalStateException("El codigo del expediente es obligatorio.");
            }
            if (estado == null || estado.trim().isEmpty()) {
                throw new IllegalStateException("El estado del expediente es obligatorio.");
            }
            return new Expediente(this);
        }
    }
}
