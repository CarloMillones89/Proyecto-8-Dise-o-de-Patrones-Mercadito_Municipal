/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package PRUEBAS;
import Controller.CatalogoController;
import Vista.PanelCatalogo;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 *
 * @author Carlo
 */
public class PruebaCatalogoProxy {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
             SwingUtilities.invokeLater(() -> {

            // Crear controlador del catálogo y carrito
            CatalogoController controller = new CatalogoController();

            // Crear panel del catálogo con usuario autorizado
            PanelCatalogo panel = new PanelCatalogo(
                    "CLIENTE",
                    controller
            );

            // Crear ventana principal de prueba
            JFrame ventana = new JFrame(
                    "Prueba del Catálogo - Mercadito Municipal"
            );

            ventana.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE
            );

            ventana.setContentPane(panel);
            ventana.setSize(850, 500);
            ventana.setLocationRelativeTo(null);
            ventana.setResizable(true);
            ventana.setVisible(true);
        });
    } 
}
