package patrones.estructurales.facade;

import modelos.BitacoraPlataforma;
import modelos.Ciudadano;
import modelos.Expediente;
import modelos.ResultadoImportacion;
import patrones.estructurales.adapter.AdaptadorSistemaAntiguo;
import patrones.estructurales.adapter.RegistroQuejaAntigua;
import patrones.estructurales.adapter.SistemaAntiguoQuejas;
import patrones.estructurales.composite.GrupoTramites;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Servicio auxiliar cohesivo de {@link MesaPartesFacade} para coordinar la importación
 * de registros heredados mediante Adapter + Composite.
 */
class CoordinadorImportacion {

    private final SistemaAntiguoQuejas sistemaAntiguo;
    private final BitacoraPlataforma bitacora;

    CoordinadorImportacion(SistemaAntiguoQuejas sistemaAntiguo, BitacoraPlataforma bitacora) {
        this.sistemaAntiguo = sistemaAntiguo;
        this.bitacora = bitacora;
    }

    ResultadoImportacion importar(BiFunction<Ciudadano, String, Expediente> registrador) {
        ResultadoImportacion resultado = new ResultadoImportacion();
        List<RegistroQuejaAntigua> registros = sistemaAntiguo.obtenerQuejasHeredadas();

        GrupoTramites grupo = new GrupoTramites();
        List<AdaptadorSistemaAntiguo> adaptadores = new ArrayList<>();
        for (RegistroQuejaAntigua reg : registros) {
            AdaptadorSistemaAntiguo adaptador = new AdaptadorSistemaAntiguo(reg, sistemaAntiguo);
            adaptadores.add(adaptador);
            grupo.agregarTramite(adaptador);
        }

        if (bitacora != null) {
            bitacora.publicar("[Composite] Grupo con " + adaptadores.size() + " tramites heredados");
        }
        grupo.procesar();

        for (AdaptadorSistemaAntiguo adaptador : adaptadores) {
            RegistroQuejaAntigua reg = adaptador.getRegistro();
            String descHeredado = reg.getId() + " (DNI: " + reg.getDni() + ", " + reg.getNombreCompleto() + ")";
            try {
                Expediente exp = registrador.apply(adaptador.getCiudadano(), adaptador.getTipoTramite());
                resultado.agregarImportado(exp);
            } catch (RuntimeException ex) {
                resultado.agregarRechazado(descHeredado, ex.getMessage());
            }
        }
        return resultado;
    }
}
