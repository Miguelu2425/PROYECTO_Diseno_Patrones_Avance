package repositorios;

import modelos.Ciudadano;
import modelos.Expediente;

/**
 * SOLID (ISP): interfaz segregada exclusivamente para operaciones de comando/escritura.
 */
public interface TramiteEscrituraRepositorio {

    /**
     * Registra un nuevo trámite y devuelve el expediente generado.
     *
     * @param ciudadano   ciudadano solicitante
     * @param tipoTramite tipo de trámite
     * @return expediente con código único asignado
     */
    Expediente registrar(Ciudadano ciudadano, String tipoTramite);

    /**
     * Cambia el estado de un expediente identificado por su código.
     *
     * @param codigo      código del expediente
     * @param estadoNuevo nuevo estado oficial
     * @return expediente actualizado
     */
    Expediente cambiarEstado(String codigo, String estadoNuevo);

    /**
     * Elimina un expediente en estado inicial 'En Revision' (soporte Undo de registro).
     *
     * @param codigo código del expediente a eliminar
     * @throws RepositorioException si no existe o no está en estado 'En Revision'
     */
    void eliminar(String codigo);
}
