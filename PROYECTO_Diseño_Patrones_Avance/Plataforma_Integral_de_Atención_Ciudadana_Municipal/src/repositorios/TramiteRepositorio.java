package repositorios;

/**
 * Patrón Repository (Arquitectura):
 * Contrato unificado de persistencia compuesto por interfaces segregadas (SOLID ISP):
 * lectura, escritura e información de origen.
 * GRASP: Fabricación Pura y Polimorfismo.
 */
public interface TramiteRepositorio extends
        TramiteLecturaRepositorio,
        TramiteEscrituraRepositorio,
        InfoOrigenRepositorio {
}
