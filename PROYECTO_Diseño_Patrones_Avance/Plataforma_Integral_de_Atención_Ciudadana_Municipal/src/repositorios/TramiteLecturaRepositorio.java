package repositorios;

import modelos.Expediente;

import java.util.List;

/**
 * SOLID (ISP): interfaz segregada exclusivamente para operaciones de consulta de expedientes.
 */
public interface TramiteLecturaRepositorio {

    /**
     * Busca un expediente por su código único.
     *
     * @param codigo código del expediente
     * @return expediente encontrado
     * @throws RepositorioException si no existe un expediente con ese código
     */
    Expediente buscarPorCodigo(String codigo);

    /**
     * Lista expedientes; filtra por DNI solo si {@code dniOpcional} no es nulo.
     *
     * @param dniOpcional DNI del ciudadano o {@code null} para listar todos
     * @return lista ordenada por fecha de registro descendente
     */
    List<Expediente> listar(String dniOpcional);
}
