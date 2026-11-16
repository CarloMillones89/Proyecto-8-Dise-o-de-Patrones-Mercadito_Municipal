/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class PruebaPanelStock {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Gestion de Stock - Mercadito Municipal");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.add(new PanelStock());
            f.setSize(700, 600);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
