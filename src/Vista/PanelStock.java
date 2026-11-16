/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import Controller.StockController;
import Modelo.Producto;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Formulario de gestion de stock (hecho a mano, igual que PanelCatalogo).
 * RF-01: verificar stock.  RF-02: ingresar / retirar stock.
 */
public class PanelStock extends JPanel {

    private final StockController controlador = new StockController();

    private JTextField txtIdProducto, txtCantidad, txtPrecioCompra;
    private JLabel lblNombre, lblStock, lblMinimo, lblEstado, lblMensaje;
    private DefaultTableModel modeloTabla;

    public PanelStock() {
        construirFormulario();
        cargarTabla();
    }

    private void construirFormulario() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("GESTION DE STOCK", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        add(titulo, BorderLayout.NORTH);

        // ---------- panel superior: datos + resultado ----------
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        txtIdProducto = new JTextField();
        txtCantidad = new JTextField();
        txtPrecioCompra = new JTextField();

        lblNombre = new JLabel("-");
        lblStock = new JLabel("-");
        lblMinimo = new JLabel("-");
        lblEstado = new JLabel("-");
        lblEstado.setFont(new Font("Arial", Font.BOLD, 14));
        lblMensaje = new JLabel(" ");

        form.add(new JLabel("ID del producto:"));   form.add(txtIdProducto);
        form.add(new JLabel("Cantidad:"));          form.add(txtCantidad);
        form.add(new JLabel("Precio de compra (solo ingreso):")); form.add(txtPrecioCompra);
        form.add(new JLabel("Producto:"));          form.add(lblNombre);
        form.add(new JLabel("Stock actual:"));      form.add(lblStock);
        form.add(new JLabel("Stock minimo:"));      form.add(lblMinimo);
        form.add(new JLabel("Estado:"));            form.add(lblEstado);

        JButton btnVerificar = new JButton("Verificar stock");
        JButton btnIngresar = new JButton("Ingresar stock");
        JButton btnRetirar = new JButton("Retirar stock");
        JButton btnActualizar = new JButton("Actualizar lista");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnVerificar);
        botones.add(btnIngresar);
        botones.add(btnRetirar);
        botones.add(btnActualizar);

        JPanel superior = new JPanel(new BorderLayout(5, 5));
        superior.add(form, BorderLayout.NORTH);
        superior.add(botones, BorderLayout.CENTER);
        superior.add(lblMensaje, BorderLayout.SOUTH);

        // ---------- tabla ----------
        modeloTabla = new DefaultTableModel(
                new Object[]{"ID", "Producto", "Stock", "Minimo", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        JTable tabla = new JTable(modeloTabla);
        tabla.setRowHeight(26);

        // al hacer clic en una fila se llena el ID
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila >= 0 && !e.getValueIsAdjusting()) {
                txtIdProducto.setText(modeloTabla.getValueAt(fila, 0).toString());
                verificar();
            }
        });

        add(superior, BorderLayout.CENTER);
        add(new JScrollPane(tabla), BorderLayout.SOUTH);
        ((JScrollPane) getComponent(2)).setPreferredSize(new Dimension(600, 200));

        // ---------- eventos ----------
        btnVerificar.addActionListener(e -> verificar());
        btnIngresar.addActionListener(e -> ingresar());
        btnRetirar.addActionListener(e -> retirar());
        btnActualizar.addActionListener(e -> cargarTabla());
    }

    // RF-01
    private void verificar() {
        Integer id = leerEntero(txtIdProducto, "ID del producto");
        if (id == null) return;

        Producto p = controlador.verificarStock(id);
        if (p == null) {
            limpiarResultado();
            lblMensaje.setText("El producto no existe.");
            return;
        }
        mostrarProducto(p);
        lblMensaje.setText(p.getMensajeEstado());
    }

    // RF-02 ingreso
    private void ingresar() {
        Integer id = leerEntero(txtIdProducto, "ID del producto");
        Integer cantidad = leerEntero(txtCantidad, "Cantidad");
        Double precio = leerDecimal(txtPrecioCompra, "Precio de compra");
        if (id == null || cantidad == null || precio == null) return;

        lblMensaje.setText(controlador.ingresarStock(id, cantidad, precio));
        refrescar(id);
    }

    // RF-02 salida
    private void retirar() {
        Integer id = leerEntero(txtIdProducto, "ID del producto");
        Integer cantidad = leerEntero(txtCantidad, "Cantidad");
        if (id == null || cantidad == null) return;

        lblMensaje.setText(controlador.retirarStock(id, cantidad));
        refrescar(id);
    }

    private void refrescar(int id) {
        Producto p = controlador.verificarStock(id);
        if (p != null) mostrarProducto(p);
        cargarTabla();
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        List<Producto> lista = controlador.listarStock();
        for (Producto p : lista) {
            modeloTabla.addRow(new Object[]{
                p.getIdProducto(), p.getNombre(), p.getStockActual(),
                p.getStockMinimo(), p.getNombreEstado()
            });
        }
    }

    private void mostrarProducto(Producto p) {
        lblNombre.setText(p.getNombre());
        lblStock.setText(String.valueOf(p.getStockActual()));
        lblMinimo.setText(String.valueOf(p.getStockMinimo()));
        lblEstado.setText(p.getNombreEstado());
        lblEstado.setForeground(colorDe(p.getNombreEstado()));
    }

    private void limpiarResultado() {
        lblNombre.setText("-");
        lblStock.setText("-");
        lblMinimo.setText("-");
        lblEstado.setText("-");
        lblEstado.setForeground(Color.BLACK);
    }

    private Color colorDe(String estado) {
        switch (estado) {
            case "DISPONIBLE": return new Color(0, 130, 0);
            case "STOCK BAJO": return new Color(210, 120, 0);
            case "AGOTADO":    return new Color(190, 0, 0);
            default:           return Color.BLACK;
        }
    }

    private Integer leerEntero(JTextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException ex) {
            lblMensaje.setText(nombre + " debe ser un numero entero.");
            return null;
        }
    }

    private Double leerDecimal(JTextField campo, String nombre) {
        try {
            return Double.parseDouble(campo.getText().trim());
        } catch (NumberFormatException ex) {
            lblMensaje.setText(nombre + " debe ser un numero.");
            return null;
        }
    }
}

