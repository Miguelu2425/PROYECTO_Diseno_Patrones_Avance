package vistas;

import modelos.CanalBitacora;

import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Canal de bitácora para la interfaz Swing: recibe trazas estructuradas del dominio
 * y las muestra en tiempo real en el área "Actividad del sistema" dentro del EDT,
 * sin secuestrar System.out mediante System.setOut.
 */
public class ObservadorActividadUI implements CanalBitacora {

    private final JTextArea areaActividad;

    public ObservadorActividadUI(JTextArea areaActividad) {
        this.areaActividad = areaActividad;
    }

    @Override
    public void registrar(String mensaje) {
        if (mensaje == null || areaActividad == null) {
            return;
        }
        SwingUtilities.invokeLater(() -> areaActividad.append(mensaje + "\n"));
    }
}
