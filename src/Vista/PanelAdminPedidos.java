package Vista;

import Singleton.DatabaseSingleton;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class PanelAdminPedidos extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Pedido", "Cliente", "DNI", "Fecha", "Modalidad",
                "Dirección", "Total S/", "Estado del pedido",
                "Medio de pago", "Estado del pago", "ID pago"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabla = new JTable(model);

    private final JComboBox<String> estadoPedido = new JComboBox<>(new String[]{
        "Pendiente", "Preparando", "Listo para recoger",
        "En camino", "Entregado", "Cancelado"
    });

    private final JComboBox<String> estadoPago = new JComboBox<>(new String[]{
        "PENDIENTE", "APROBADO", "RECHAZADO"
    });

    public PanelAdminPedidos() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel("Administración de pedidos");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        tabla.setRowHeight(28);
        tabla.setAutoCreateRowSorter(true);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // El ID del pago se conserva en el modelo, pero no se muestra.
        tabla.removeColumn(tabla.getColumnModel().getColumn(10));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton actualizarPedido = new JButton("Actualizar estado del pedido");
        JButton actualizarPago = new JButton("Actualizar estado del pago");
        JButton recargar = new JButton("Recargar pedidos");

        acciones.add(new JLabel("Estado del pedido:"));
        acciones.add(estadoPedido);
        acciones.add(actualizarPedido);
        acciones.add(new JLabel("Estado del pago:"));
        acciones.add(estadoPago);
        acciones.add(actualizarPago);
        acciones.add(recargar);
        add(acciones, BorderLayout.SOUTH);

        actualizarPedido.addActionListener(e -> actualizarEstadoPedido());
        actualizarPago.addActionListener(e -> actualizarEstadoPago());
        recargar.addActionListener(e -> cargar());

        cargar();
    }

    private void cargar() {
        model.setRowCount(0);

        String sql =
                "SELECT p.id_pedido, p.nombre_cliente, p.dni_cliente, "
                + "p.fecha_pedido, p.tipo_pedido, p.direccion_entrega, "
                + "p.total, p.estado AS estado_pedido, "
                + "ISNULL(pg.metodo_pago, 'SIN PAGO') AS metodo_pago, "
                + "ISNULL(pg.estado_pago, 'SIN PAGO') AS estado_pago, "
                + "ISNULL(pg.id_pago, 0) AS id_pago "
                + "FROM dbo.Pedido p "
                + "OUTER APPLY ("
                + " SELECT TOP 1 id_pago, metodo_pago, estado_pago "
                + " FROM dbo.Pago "
                + " WHERE id_pedido = p.id_pedido "
                + " ORDER BY fecha_pago DESC, id_pago DESC"
                + ") pg "
                + "ORDER BY p.fecha_pedido DESC";

        try (PreparedStatement ps = DatabaseSingleton.getInstancia()
                .getConexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id_pedido"),
                    rs.getString("nombre_cliente"),
                    rs.getString("dni_cliente"),
                    rs.getTimestamp("fecha_pedido"),
                    rs.getString("tipo_pedido"),
                    rs.getString("direccion_entrega"),
                    rs.getBigDecimal("total"),
                    rs.getString("estado_pedido"),
                    rs.getString("metodo_pago"),
                    rs.getString("estado_pago"),
                    rs.getInt("id_pago")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al consultar pedidos: " + ex.getMessage(),
                    "Administración", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int obtenerFilaSeleccionada() {
        int row = tabla.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un pedido.");
            return -1;
        }
        return tabla.convertRowIndexToModel(row);
    }

    private void actualizarEstadoPedido() {
        int row = obtenerFilaSeleccionada();
        if (row < 0) {
            return;
        }

        int idPedido = ((Number) model.getValueAt(row, 0)).intValue();
        String nuevoEstado = (String) estadoPedido.getSelectedItem();

        try (CallableStatement cs = DatabaseSingleton.getInstancia()
                .getConexion().prepareCall(
                        "{call dbo.sp_actualizar_estado_pedido(?,?)}")) {
            cs.setInt(1, idPedido);
            cs.setString(2, nuevoEstado);
            cs.execute();

            JOptionPane.showMessageDialog(this,
                    "Estado de entrega del pedido actualizado.");
            cargar();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo actualizar el estado del pedido: "
                    + ex.getMessage(),
                    "Administración", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarEstadoPago() {
        int row = obtenerFilaSeleccionada();
        if (row < 0) {
            return;
        }

        int idPedido = ((Number) model.getValueAt(row, 0)).intValue();
        int idPago = ((Number) model.getValueAt(row, 10)).intValue();

        if (idPago <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Este pedido todavía no tiene un registro de pago.");
            return;
        }

        String nuevoEstado = (String) estadoPago.getSelectedItem();

        try (CallableStatement cs = DatabaseSingleton.getInstancia()
                .getConexion().prepareCall(
                        "{call dbo.sp_actualizar_estado_pago_pedido(?,?)}")) {
            cs.setInt(1, idPedido);
            cs.setString(2, nuevoEstado);
            cs.execute();

            JOptionPane.showMessageDialog(this,
                    "Estado del pago actualizado.");
            cargar();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo actualizar el estado del pago: "
                    + ex.getMessage(),
                    "Administración", JOptionPane.ERROR_MESSAGE);
        }
    }
}
