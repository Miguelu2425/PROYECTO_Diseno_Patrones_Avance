package vistas;

import controladores.ControladorBitacora;
import controladores.ControladorHistorial;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.awt.Color;
import java.awt.Component;
import java.util.concurrent.ExecutionException;

/**
 * Vista Helper (GRASP Fabricación Pura / Alta Cohesión):
 * Centraliza la interacción de usuario para la operación de Deshacer (Undo).
 * SOLID (ISP): depende exclusivamente de {@link ControladorHistorial} y {@link ControladorBitacora}.
 */
public final class AccionDeshacer {

    private AccionDeshacer() {
    }

    public static void actualizarEstadoControles(ControladorHistorial controlador,
                                                 JButton btnDeshacer,
                                                 JLabel lblUltimaAccion) {
        boolean puede = controlador.puedeDeshacer();
        if (btnDeshacer != null) {
            btnDeshacer.setEnabled(puede);
        }
        if (lblUltimaAccion != null) {
            if (puede) {
                String desc = controlador.descripcionUltimaAccion();
                lblUltimaAccion.setText("Última acción: " + (desc != null ? desc : ""));
                lblUltimaAccion.setForeground(new Color(40, 55, 75));
            } else {
                lblUltimaAccion.setText("Sin acciones para deshacer");
                lblUltimaAccion.setForeground(new Color(130, 140, 155));
            }
        }
    }

    public static void ejecutarDeshacer(Component padre,
                                        ControladorHistorial controlador,
                                        ControladorBitacora bitacora,
                                        JButton btnDeshacer,
                                        Runnable alFinalizar) {
        if (!controlador.puedeDeshacer()) {
            JOptionPane.showMessageDialog(padre,
                    "No hay acciones para deshacer.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String descripcion = controlador.descripcionUltimaAccion();
        int resp = JOptionPane.showConfirmDialog(padre,
                "¿Desea deshacer la siguiente acción?\n" + descripcion,
                "Confirmar Deshacer",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (resp != JOptionPane.YES_OPTION) {
            return;
        }

        if (btnDeshacer != null) {
            btnDeshacer.setEnabled(false);
        }

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return controlador.deshacerUltimaAccion();
            }

            @Override
            protected void done() {
                try {
                    String revertida = get();
                    if (bitacora != null) {
                        bitacora.registrarActividad("[Deshacer UI] Acción revertida con éxito: " + revertida);
                    }
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(padre,
                            "Error al deshacer la acción: " + causa.getMessage(),
                            "Error al deshacer", JOptionPane.ERROR_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    if (alFinalizar != null) {
                        alFinalizar.run();
                    }
                }
            }
        };
        worker.execute();
    }
}
