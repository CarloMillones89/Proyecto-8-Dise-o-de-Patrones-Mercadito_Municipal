package Vista;

import Singleton.DatabaseSingleton;
import java.awt.BorderLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** Reportes administrativos consultados directamente desde SQL Server. */
public class PanelReportes extends JPanel {
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Indicador", "Resultado"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabla = new JTable(model);
    private final JLabel estado = new JLabel(" ");

    // Todas las consultas usan columnas definidas en el esquema base del proyecto.
    // Se evita productos.activo porque algunas instalaciones existentes no tienen esa columna.
    private final Map<String, String> consultas = new LinkedHashMap<>();

    public PanelReportes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel titulo = new JLabel("Reportes del mercado");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 23));
        JButton actualizar = new JButton("Actualizar reportes");
        JPanel north = new JPanel(new BorderLayout());
        north.add(titulo, BorderLayout.WEST);
        north.add(actualizar, BorderLayout.EAST);
        add(north, BorderLayout.NORTH);

        tabla.setRowHeight(30);
        tabla.setFillsViewportHeight(true);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        estado.setHorizontalAlignment(SwingConstants.LEFT);
        add(estado, BorderLayout.SOUTH);

        registrarConsultas();
        actualizar.addActionListener(e -> cargar());
        cargar();
    }

    private void registrarConsultas() {
        consultas.put("Pedidos registrados", "SELECT COUNT(*) FROM dbo.Pedido");
        consultas.put("Pedidos pendientes de atención",
                "SELECT COUNT(*) FROM dbo.Pedido WHERE estado NOT IN ('Entregado','Cancelado')");
        consultas.put("Pedidos con delivery",
                "SELECT COUNT(*) FROM dbo.Pedido WHERE tipo_pedido = 'DELIVERY'");
        consultas.put("Pedidos con recojo en tienda",
                "SELECT COUNT(*) FROM dbo.Pedido WHERE tipo_pedido = 'TIENDA'");
        consultas.put("Total de pagos aprobados (S/)",
                "SELECT COALESCE(SUM(monto), 0) FROM dbo.Pago WHERE estado_pago = 'APROBADO'");
        consultas.put("Pagos pendientes", 
                "SELECT COUNT(*) FROM dbo.Pago WHERE estado_pago = 'PENDIENTE'");
        consultas.put("Pagos rechazados", 
                "SELECT COUNT(*) FROM dbo.Pago WHERE estado_pago = 'RECHAZADO'");
        consultas.put("Productos registrados", "SELECT COUNT(*) FROM dbo.productos");
        consultas.put("Unidades disponibles en inventario",
                "SELECT COALESCE(SUM(stock_actual), 0) FROM dbo.productos");
        consultas.put("Productos con stock crítico",
                "SELECT COUNT(*) FROM dbo.productos WHERE stock_actual <= stock_minimo");
    }

    private void cargar() {
        model.setRowCount(0);
        int errores = 0;
        StringBuilder detalleErrores = new StringBuilder();

        try {
            Connection conexion = DatabaseSingleton.getInstancia().getConexion();
            if (conexion == null || conexion.isClosed()) {
                throw new SQLException("No hay una conexión activa con SQL Server.");
            }

            for (Map.Entry<String, String> consulta : consultas.entrySet()) {
                try (PreparedStatement ps = conexion.prepareStatement(consulta.getValue());
                     ResultSet rs = ps.executeQuery()) {
                    Object valor = rs.next() ? rs.getObject(1) : 0;
                    if (valor == null) valor = 0;
                    model.addRow(new Object[]{consulta.getKey(), valor});
                } catch (SQLException ex) {
                    errores++;
                    model.addRow(new Object[]{consulta.getKey(), "No disponible"});
                    detalleErrores.append("• ").append(consulta.getKey())
                            .append(": ").append(ex.getMessage()).append("\n");
                }
            }

            if (errores == 0) {
                estado.setText("Reportes actualizados correctamente.");
            } else {
                estado.setText("Se mostraron los indicadores disponibles; " + errores
                        + " consulta(s) requieren revisión.");
                JOptionPane.showMessageDialog(this,
                        "Algunos indicadores no pudieron consultarse:\n\n" + detalleErrores,
                        "Reportes parcialmente disponibles", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            estado.setText("No fue posible conectar con la base de datos.");
            JOptionPane.showMessageDialog(this,
                    "No se pudieron generar los reportes: " + ex.getMessage(),
                    "Error de reportes", JOptionPane.ERROR_MESSAGE);
        }
    }
}
