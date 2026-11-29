/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Vista;

import DAO.IProductoDAO;
import DAO.ProductoDAOProxy;
import Modelo.Producto;
import Controller.CatalogoController;

import java.awt.*;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author Carlo
 */
public class PanelCatalogo extends JPanel {
     private final IProductoDAO productoDAO;
    private final CatalogoController controller;

    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;

    private JTextField txtBuscar;
    private JSpinner spnCantidad;
    private JLabel titulo;

    private int stockSeleccionado = 0;

    public PanelCatalogo(String rol) {
        this(rol, new CatalogoController());
    }

    public PanelCatalogo(String rol, CatalogoController controller) {

        if (controller == null) {
            throw new IllegalArgumentException(
                    "El controlador no puede ser nulo."
            );
        }

        this.controller = controller;

        productoDAO = new ProductoDAOProxy(rol);

        inicializarComponentes();
        cargarProductos();
    }

    // INICIALIZAR COMPONENTES
    private void inicializarComponentes() {

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(235, 238, 242));

        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // TÍTULO
        titulo = new JLabel("CATÁLOGO DE PRODUCTOS");

        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setBorder(
                BorderFactory.createEmptyBorder(10, 5, 10, 5)
        );

        // BARRA DE ACCIONES
        JPanel barraAcciones = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 8)
        );

        barraAcciones.setBackground(new Color(215, 220, 228));

        JButton btnRetroceder = new JButton("Retroceder");

        txtBuscar = new JTextField(18);

        JButton btnBuscar = new JButton("Buscar");
        JButton btnAgregar = new JButton("Agregar al carrito");
        JButton btnVerCarrito = new JButton("Ver carrito");
        JButton btnActualizar = new JButton("Actualizar");

        barraAcciones.add(btnRetroceder);
        barraAcciones.add(new JLabel("Buscar:"));
        barraAcciones.add(txtBuscar);
        barraAcciones.add(btnBuscar);
        barraAcciones.add(btnAgregar);
        barraAcciones.add(btnActualizar);
        barraAcciones.add(btnVerCarrito);
        // ENCABEZADO
        JPanel encabezado = new JPanel(
                new BorderLayout(5, 8)
        );

        encabezado.setBackground(new Color(235, 238, 242));

        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(barraAcciones, BorderLayout.CENTER);

        add(encabezado, BorderLayout.NORTH);

        // TABLA
        modeloTabla = new DefaultTableModel(
                new Object[]{
                    "ID",
                    "Código de barras",
                    "Producto",
                    "Precio",
                    "Stock",
                    "Categoría"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaProductos = new JTable(modeloTabla);

        tablaProductos.setRowHeight(28);

        tablaProductos.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tablaProductos.getTableHeader()
                .setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(tablaProductos);

        add(scroll, BorderLayout.CENTER);

        // PANEL DE CANTIDAD
        JPanel panelCantidad = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 8)
        );

        panelCantidad.setBackground(new Color(235, 238, 242));

        JLabel lblCantidad = new JLabel(
                "Cantidad del producto seleccionado:"
        );

        spnCantidad = new JSpinner(
                new SpinnerNumberModel(1, 1, 1, 1)
        );

        panelCantidad.add(lblCantidad);
        panelCantidad.add(spnCantidad);

        add(panelCantidad, BorderLayout.SOUTH);

        // EVENTOS
        btnVerCarrito.addActionListener(e -> mostrarCarrito());
        btnActualizar.addActionListener(e -> cargarProductos());

        btnBuscar.addActionListener(e ->
                filtrarProductos(txtBuscar.getText().trim())
        );

        txtBuscar.addActionListener(e ->
                filtrarProductos(txtBuscar.getText().trim())
        );

        btnAgregar.addActionListener(e -> agregarAlCarrito());

        btnRetroceder.addActionListener(e -> cerrarVentana());

        tablaProductos.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        actualizarStockSeleccionado();
                    }
                });

        tablaProductos.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent e) {

                        if (e.getClickCount() == 2) {
                            agregarAlCarrito();
                        }
                    }
                }
        );
    }

    // CONSULTAR PRODUCTOS
    private void cargarProductos() {

        modeloTabla.setRowCount(0);

        try {

            List<Producto> productos =
                    productoDAO.consultarProductosDisponibles();

            mostrarProductos(productos);

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al cargar los productos: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // BUSCAR PRODUCTOS
    private void filtrarProductos(String texto) {

        modeloTabla.setRowCount(0);

        try {

            List<Producto> productos =
                    productoDAO.consultarProductosDisponibles();

            for (Producto producto : productos) {

                String nombre = producto.getNombre() == null
                        ? "" : producto.getNombre();

                String codigo = producto.getCodigoBarras() == null
                        ? "" : producto.getCodigoBarras();

                if (nombre.toLowerCase().contains(texto.toLowerCase())
                        || codigo.contains(texto)) {

                    agregarFila(producto);
                }
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al buscar productos: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // MOSTRAR PRODUCTOS
    private void mostrarProductos(List<Producto> productos) {

        for (Producto producto : productos) {
            agregarFila(producto);
        }
    }

    // AGREGAR FILA A LA TABLA
    private void agregarFila(Producto producto) {

        modeloTabla.addRow(new Object[]{
            producto.getIdProducto(),
            producto.getCodigoBarras(),
            producto.getNombre(),
            producto.getPrecioVenta(),
            producto.getStockActual(),
            producto.getCategoria()
        });
    }

    // ACTUALIZAR CANTIDAD MÁXIMA SEGÚN STOCK
    private void actualizarStockSeleccionado() {

        int fila = tablaProductos.getSelectedRow();

        if (fila == -1) {
            stockSeleccionado = 0;

            spnCantidad.setModel(
                    new SpinnerNumberModel(1, 1, 1, 1)
            );

            return;
        }

        int filaModelo =
                tablaProductos.convertRowIndexToModel(fila);

        stockSeleccionado = Integer.parseInt(
                modeloTabla.getValueAt(filaModelo, 4).toString()
        );

        spnCantidad.setModel(
                new SpinnerNumberModel(
                        1, 1, Math.max(1, stockSeleccionado), 1
                )
        );
    }

    // AGREGAR PRODUCTO AL CARRITO
    private void agregarAlCarrito() {

        int fila = tablaProductos.getSelectedRow();

        if (fila == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un producto del catálogo."
            );

            return;
        }

        try {

            int filaModelo =
                    tablaProductos.convertRowIndexToModel(fila);

            int id = Integer.parseInt(
                    modeloTabla.getValueAt(filaModelo, 0).toString()
            );

            String codigo =
                    modeloTabla.getValueAt(filaModelo, 1).toString();

            String nombre =
                    modeloTabla.getValueAt(filaModelo, 2).toString();

            double precio = Double.parseDouble(
                    modeloTabla.getValueAt(filaModelo, 3).toString()
            );

            int stock = Integer.parseInt(
                    modeloTabla.getValueAt(filaModelo, 4).toString()
            );

            String categoria =
                    modeloTabla.getValueAt(filaModelo, 5).toString();

            int cantidad = (int) spnCantidad.getValue();

            if (stock <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Este producto no tiene stock disponible."
                );

                return;
            }

            if (cantidad > stock) {

                JOptionPane.showMessageDialog(
                        this,
                        "La cantidad supera el stock disponible."
                );

                return;
            }

            Producto producto = new Producto(
                    id, codigo, nombre, precio, stock, categoria
            );

            controller.agregarAlCarrito(producto, cantidad);

            JOptionPane.showMessageDialog(
                    this,
                    nombre + " agregado al carrito correctamente."
            );

            spnCantidad.setValue(1);

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al leer los datos del producto."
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
    private void mostrarCarrito() {

        JFrame ventanaCarrito = new JFrame("Mi carrito - Mercadito Municipal");

        PanelCarrito panelCarrito = new PanelCarrito(
                controller,
                null
        );

        ventanaCarrito.setContentPane(panelCarrito);
        ventanaCarrito.setSize(850, 500);
        ventanaCarrito.setLocationRelativeTo(this);
        ventanaCarrito.setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        ventanaCarrito.setVisible(true);
    }
    // CERRAR VENTANA
    private void cerrarVentana() {

        Window ventana = SwingUtilities.getWindowAncestor(this);

        if (ventana != null) {
            ventana.dispose();
        }
    }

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
