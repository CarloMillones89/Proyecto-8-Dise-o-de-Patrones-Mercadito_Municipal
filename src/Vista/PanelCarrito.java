/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Vista;
import Controller.CatalogoController;
import Modelo.DetalleCarrito;
import Modelo.Producto;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
/**
 *
 * @author Carlo
 */
public class PanelCarrito extends javax.swing.JPanel {

    private final CatalogoController controller;

    private JTable tablaCarrito;
    private DefaultTableModel modeloTabla;
    private JSpinner spCantidad;
    private JLabel lblTotal;

    private final Runnable alContinuarPago;

    public PanelCarrito(CatalogoController controller, Runnable alContinuarPago) {

        this.controller = controller;
        this.alContinuarPago = alContinuarPago;

        inicializarComponentes();
        cargarCarrito();
    }

    private void inicializarComponentes() {

        setLayout(new BorderLayout(10, 10));
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

    // TÍTULO
    JLabel titulo = new JLabel("MI CARRITO DE COMPRAS");
    titulo.setFont(new Font("Arial", Font.BOLD, 22));
    titulo.setBorder(
            BorderFactory.createEmptyBorder(5, 5, 10, 5)
    );

    // BARRA DE ACCIONES SUPERIOR
    JPanel barraAcciones = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 8)
    );

    barraAcciones.setBackground(new Color(215, 220, 228));

    spCantidad = new JSpinner(
            new SpinnerNumberModel(1, 1, 1000, 1)
    );

    JButton btnActualizar = new JButton("Actualizar cantidad");
    JButton btnEliminar = new JButton("Eliminar producto");
    JButton btnVolver = new JButton("Volver al catálogo");

    barraAcciones.add(new JLabel("Cantidad:"));
    barraAcciones.add(spCantidad);
    barraAcciones.add(btnActualizar);
    barraAcciones.add(btnEliminar);
    barraAcciones.add(btnVolver);

    // ENCABEZADO
    JPanel encabezado = new JPanel(
            new BorderLayout(5, 8)
    );

    encabezado.setBackground(Color.WHITE);
    encabezado.add(titulo, BorderLayout.NORTH);
    encabezado.add(barraAcciones, BorderLayout.CENTER);

    add(encabezado, BorderLayout.NORTH);

    // TABLA
    modeloTabla = new DefaultTableModel(
            new Object[]{
                "ID", "Producto", "Precio", "Cantidad", "Subtotal"
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    tablaCarrito = new JTable(modeloTabla);
    tablaCarrito.setRowHeight(28);

    tablaCarrito.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
    );

    tablaCarrito.getTableHeader()
            .setReorderingAllowed(false);

    JScrollPane scroll = new JScrollPane(tablaCarrito);

    add(scroll, BorderLayout.CENTER);

    // PANEL INFERIOR: TOTAL Y PAGO
    JPanel panelTotal = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 8)
    );

    panelTotal.setBackground(Color.WHITE);

    lblTotal = new JLabel("Total: S/ 0.00");
    lblTotal.setFont(new Font("Arial", Font.BOLD, 18));

    JButton btnContinuar = new JButton("Continuar al pago");
    btnContinuar.setFont(new Font("Arial", Font.BOLD, 14));

    panelTotal.add(lblTotal);
    panelTotal.add(btnContinuar);

    add(panelTotal, BorderLayout.SOUTH);

    // EVENTOS
    tablaCarrito.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) {
            actualizarSelectorCantidad();
        }
    });

    btnActualizar.addActionListener(e -> modificarCantidad());
    btnEliminar.addActionListener(e -> eliminarProducto());

    btnVolver.addActionListener(e -> {
        JOptionPane.showMessageDialog(
                this,
                "Aquí regresaremos al catálogo."
        );
    });

    btnContinuar.addActionListener(e -> continuarPago());
    }

    public void cargarCarrito() {

        modeloTabla.setRowCount(0);

        NumberFormat formato = NumberFormat.getNumberInstance(
                Locale.forLanguageTag("es-PE")
        );

        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);

        for (DetalleCarrito detalle : controller.obtenerProductosCarrito()) {

            Producto producto = detalle.getProducto();

            modeloTabla.addRow(new Object[]{
                producto.getIdProducto(),
                producto.getNombre(),
                "S/ " + formato.format(producto.getPrecioVenta()),
                detalle.getCantidad(),
                "S/ " + formato.format(detalle.calcularSubtotal())
            });
        }

        lblTotal.setText(
                "Total: S/ " + formato.format(controller.obtenerTotal())
        );
    }

    private void actualizarSelectorCantidad() {

        int fila = tablaCarrito.getSelectedRow();

        if (fila == -1) {
            return;
        }

        int idProducto = (int) modeloTabla.getValueAt(fila, 0);

        for (DetalleCarrito detalle : controller.obtenerProductosCarrito()) {

            if (detalle.getProducto().getIdProducto() == idProducto) {

                int stock = detalle.getProducto().getStockActual();

                SpinnerNumberModel modelo = new SpinnerNumberModel(
                        detalle.getCantidad(),
                        1,
                        Math.max(1, stock),
                        1
                );

                spCantidad.setModel(modelo);
                break;
            }
        }
    }

    private void modificarCantidad() {

        int fila = tablaCarrito.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un producto del carrito."
            );
            return;
        }

        try {

            int idProducto = (int) modeloTabla.getValueAt(fila, 0);
            int cantidad = (int) spCantidad.getValue();

            controller.modificarCantidad(idProducto, cantidad);

            cargarCarrito();

            JOptionPane.showMessageDialog(
                    this,
                    "Cantidad actualizada correctamente."
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void eliminarProducto() {

        int fila = tablaCarrito.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un producto para eliminar."
            );
            return;
        }

        int idProducto = (int) modeloTabla.getValueAt(fila, 0);

        controller.eliminarDelCarrito(idProducto);

        cargarCarrito();

        JOptionPane.showMessageDialog(
                this,
                "Producto eliminado del carrito."
        );
    }

    private void continuarPago() {

        if (controller.carritoEstaVacio()) {

            JOptionPane.showMessageDialog(
                    this,
                    "El carrito está vacío."
            );

            return;
        }

        if (alContinuarPago != null) {
            alContinuarPago.run();
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
