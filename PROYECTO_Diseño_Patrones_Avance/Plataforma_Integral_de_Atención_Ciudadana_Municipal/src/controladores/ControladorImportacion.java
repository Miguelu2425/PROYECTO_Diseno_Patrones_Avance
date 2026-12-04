package controladores;

import modelos.ResultadoImportacion;

/**
 * SOLID (ISP): interfaz segregada para el panel de importación del sistema antiguo.
 */
public interface ControladorImportacion {

    ResultadoImportacion importarQuejasAntiguas();
}
