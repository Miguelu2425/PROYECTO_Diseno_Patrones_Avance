package pruebas;

import controladores.AtencionController;
import patrones.creacionales.builder.Expediente;
import patrones.estructurales.facade.MesaPartesFacade;
import repositorios.TramiteRepositorioMemoria;

import java.util.List;

/**
 * Simulación y verificación del flujo manual de usuario aislado en memoria:
 * 1. Registrar un trámite en REGISTRO
 * 2. Ir a SEGUIMIENTO > Mis solicitudes, avanzar a 'Atendido'
 * 3. Pulsar 'Deshacer última acción' -> ver estado volver a 'En Revision' con trazas [Command], [Memento], [Observer]
 * 4. Deshacer de nuevo -> elimina el trámite de la tabla
 * 5. Con la pila vacía -> el botón queda deshabilitado y se muestra 'Sin acciones para deshacer'
 */
public class PruebaFlujoManual {

    private static int ok = 0;
    private static int fallo = 0;

    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println(" SIMULACION DEL FLUJO MANUAL DE USUARIO (COMMAND & MEMENTO EN MEMORIA)");
        System.out.println("======================================================================");
        MesaPartesFacade facade = new MesaPartesFacade(new TramiteRepositorioMemoria());
        AtencionController c = new AtencionController(facade);

        System.out.println("\n>>> PASO 1: Inicio de la aplicación");
        verificar("Estado inicial de repositorio indica modo memoria",
                c.estadoConexion().contains("memoria"));
        verificar("Inicialmente no hay acciones para deshacer", !c.puedeDeshacer());
        verificar("Inicialmente descripcionUltimaAccion es null", c.descripcionUltimaAccion() == null);

        System.out.println("\n>>> PASO 2: REGISTRO > Registrar trámite");
        Expediente exp = c.atenderCiudadano("74859612", "Gonzalo Solar Silva", "gonzalo@test.com", "reclamo");
        verificar("Expediente creado en estado 'En Revision'",
                exp != null && "En Revision".equals(exp.getEstado()));
        verificar("Situacion inicial mapeada como 'En espera'",
                "En espera".equals(c.situacionEstado(exp.getEstado())));
        verificar("puedeDeshacer() pasa a true tras registrar", c.puedeDeshacer());

        System.out.println("\n>>> PASO 3: SEGUIMIENTO > Mis solicitudes (Ver tabla y avanzar a Atendido)");
        List<Expediente> solicitudes = c.listarMisSolicitudes("74859612");
        verificar("Listado filtrado contiene exactamente 1 solicitud", solicitudes.size() == 1);

        Expediente expAtendido = c.avanzarEstado(exp.getCodigo());
        verificar("Avance lleva el expediente a 'Atendido'",
                "Atendido".equals(expAtendido.getEstado()));

        System.out.println("\n>>> PASO 4: Pulsar botón 'Deshacer última acción'");
        String deshecho1 = c.deshacerUltimaAccion();
        verificar("Primer deshacer retorna descripcion de avance",
                deshecho1 != null && deshecho1.contains("Avanzar " + exp.getCodigo()));

        List<Expediente> tablaTrasDeshacer1 = c.listarMisSolicitudes("74859612");
        verificar("Tras primer deshacer el expediente vuelve a 'En Revision'",
                tablaTrasDeshacer1.size() == 1 && "En Revision".equals(tablaTrasDeshacer1.get(0).getEstado()));

        System.out.println("\n>>> PASO 5: Pulsar botón 'Deshacer última acción' de nuevo");
        String deshecho2 = c.deshacerUltimaAccion();
        verificar("Segundo deshacer retorna descripcion de registro",
                deshecho2 != null && deshecho2.contains("Registrar tramite"));

        List<Expediente> tablaTrasDeshacer2 = c.listarMisSolicitudes("74859612");
        verificar("Tras segundo deshacer el expediente fue eliminado", tablaTrasDeshacer2.isEmpty());
        verificar("Pila de deshacer queda vacia", !c.puedeDeshacer());

        System.out.println("\n=== RESULTADO PRUEBA FLUJO MANUAL: " + ok + " OK, " + fallo + " FALLO ===");
        if (fallo > 0) {
            throw new AssertionError("PruebaFlujoManual finalizo con " + fallo + " fallos.");
        }
    }

    private static void verificar(String descripcion, boolean condicion) {
        if (condicion) {
            System.out.println("[OK]    " + descripcion);
            ok++;
        } else {
            System.out.println("[FALLO] " + descripcion);
            fallo++;
        }
    }
}
