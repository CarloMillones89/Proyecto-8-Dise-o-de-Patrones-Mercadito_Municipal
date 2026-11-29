package DAO;

import Modelo.DetalleCarrito;
import Modelo.SesionUsuario;
import Singleton.DatabaseSingleton;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CompraDAO {

    public int registrarCompra(SesionUsuario cliente, List<DetalleCarrito> items,
            String tipo, String direccion, double envio, String metodoPago,
            String estadoPago) throws SQLException {

        if (cliente == null) {
            throw new SQLException("No se recibió la sesión del cliente.");
        }
        if (items == null || items.isEmpty()) {
            throw new SQLException("El carrito está vacío.");
        }
        if (!"TIENDA".equalsIgnoreCase(tipo) && !"DELIVERY".equalsIgnoreCase(tipo)) {
            throw new SQLException("Modalidad de compra no válida.");
        }
        if ("DELIVERY".equalsIgnoreCase(tipo)
                && (direccion == null || direccion.trim().isEmpty())) {
            throw new SQLException("La dirección es obligatoria para delivery.");
        }
        // Tarifario único de la aplicación: recojo S/ 0.00, delivery S/ 5.00.
        double envioEsperado = "DELIVERY".equalsIgnoreCase(tipo) ? 5.00 : 0.00;
        if (Math.abs(envio - envioEsperado) > 0.001) {
            throw new SQLException("El costo de envío no corresponde a la modalidad seleccionada.");
        }
        if (metodoPago == null || !("EFECTIVO".equalsIgnoreCase(metodoPago)
                || "YAPE".equalsIgnoreCase(metodoPago)
                || "TARJETA".equalsIgnoreCase(metodoPago))) {
            throw new SQLException("Medio de pago no válido.");
        }
        if (estadoPago == null || !("PENDIENTE".equalsIgnoreCase(estadoPago)
                || "APROBADO".equalsIgnoreCase(estadoPago)
                || "RECHAZADO".equalsIgnoreCase(estadoPago))) {
            throw new SQLException("Estado de pago no válido.");
        }

        Connection cn = DatabaseSingleton.getInstancia().getConexion();
        boolean autoCommitOriginal = cn.getAutoCommit();

        try {
            cn.setAutoCommit(false);

            double subtotal = 0;
            int cantidadTotal = 0;
            StringBuilder nombresProductos = new StringBuilder();

            for (DetalleCarrito detalle : items) {
                if (detalle == null || detalle.getProducto() == null || detalle.getCantidad() <= 0) {
                    throw new SQLException("El carrito contiene un artículo inválido.");
                }
                if (detalle.getProducto().getPrecioVenta() <= 0) {
                    throw new SQLException("El precio de un producto no es válido.");
                }
                subtotal += detalle.calcularSubtotal();
                cantidadTotal += detalle.getCantidad();
                if (nombresProductos.length() > 0) {
                    nombresProductos.append(", ");
                }
                nombresProductos.append(detalle.getProducto().getNombre());
            }

            double total = subtotal + envioEsperado;
            int idPedido;

            // Leer las columnas reales de Pedido. Algunas instalaciones antiguas
            // tienen producto NOT NULL y otras incluyen además id_usuario.
            List<String> columnasDisponibles = new ArrayList<>();
            int longitudProducto = 120;
            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT TOP (0) * FROM dbo.Pedido")) {
                ResultSetMetaData md = rs.getMetaData();
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    String nombre = md.getColumnName(i).toLowerCase();
                    columnasDisponibles.add(nombre);
                    if ("producto".equals(nombre)) {
                        longitudProducto = md.getColumnDisplaySize(i);
                    }
                }
            }

            List<String> columnas = new ArrayList<>();
            List<Object> valores = new ArrayList<>();

            agregar(columnas, valores, "nombre_cliente", cliente.getNombre());
            agregar(columnas, valores, "dni_cliente",
                    cliente.getDni() == null ? "00000000" : cliente.getDni());

            // Compatibilidad con la tabla antigua: producto es obligatorio.
            if (columnasDisponibles.contains("producto")) {
                String resumen = nombresProductos.toString();
                if (resumen.length() > longitudProducto) {
                    resumen = resumen.substring(0, longitudProducto);
                }
                agregar(columnas, valores, "producto", resumen);
            }
            if (columnasDisponibles.contains("cantidad")) {
                agregar(columnas, valores, "cantidad", cantidadTotal);
            }
            if (columnasDisponibles.contains("precio_unitario")) {
                // Precio promedio ponderado para conservar el total de los detalles.
                agregar(columnas, valores, "precio_unitario",
                        cantidadTotal == 0 ? BigDecimal.ZERO
                                : BigDecimal.valueOf(subtotal / cantidadTotal));
            }

            agregar(columnas, valores, "total", BigDecimal.valueOf(total));
            agregar(columnas, valores, "estado", "Pendiente");
            agregar(columnas, valores, "tipo_pedido", tipo);
            agregar(columnas, valores, "direccion_entrega",
                    "DELIVERY".equalsIgnoreCase(tipo) ? direccion : null);
            agregar(columnas, valores, "costo_envio", BigDecimal.valueOf(envioEsperado));

            if (columnasDisponibles.contains("id_usuario")) {
                agregar(columnas, valores, "id_usuario", cliente.getIdUsuario());
            }

            StringBuilder sql = new StringBuilder("INSERT INTO dbo.Pedido (");
            for (int i = 0; i < columnas.size(); i++) {
                if (i > 0) sql.append(",");
                sql.append(columnas.get(i));
            }
            sql.append(") VALUES (");
            for (int i = 0; i < valores.size(); i++) {
                if (i > 0) sql.append(",");
                sql.append("?");
            }
            sql.append("); SELECT CAST(SCOPE_IDENTITY() AS INT) AS id_pedido;");

            try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {
                for (int i = 0; i < valores.size(); i++) {
                    Object valor = valores.get(i);
                    if (valor == null) {
                        ps.setNull(i + 1, Types.VARCHAR);
                    } else if (valor instanceof Integer) {
                        ps.setInt(i + 1, (Integer) valor);
                    } else if (valor instanceof BigDecimal) {
                        ps.setBigDecimal(i + 1, (BigDecimal) valor);
                    } else {
                        ps.setString(i + 1, valor.toString());
                    }
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("No se pudo recuperar el número del pedido.");
                    idPedido = rs.getInt("id_pedido");
                }
            }

            // Guardar cada artículo en el detalle y descontar su stock.
            // Todo ocurre dentro de la misma transacción: si falla un artículo,
            // se revierten también la cabecera, los detalles y el pago.
            String detalleSql = "INSERT dbo.DetallePedido"
                    + "(id_pedido,id_producto,cantidad,precio_unitario,subtotal) VALUES(?,?,?,?,?)";
            for (DetalleCarrito detalle : items) {
                try (PreparedStatement ps = cn.prepareStatement(detalleSql)) {
                    ps.setInt(1, idPedido);
                    ps.setInt(2, detalle.getProducto().getIdProducto());
                    ps.setInt(3, detalle.getCantidad());
                    ps.setBigDecimal(4, BigDecimal.valueOf(detalle.getProducto().getPrecioVenta()));
                    ps.setBigDecimal(5, BigDecimal.valueOf(detalle.calcularSubtotal()));
                    ps.executeUpdate();
                }
                // Descuento atómico de inventario dentro de la misma transacción.
                // No depende de dbo.sp_descontar_stock, que puede faltar en bases antiguas.
                // La condición stock_actual >= cantidad evita que el inventario quede negativo.
                String stockSql = "UPDATE dbo.productos WITH (UPDLOCK, ROWLOCK) "
                        + "SET stock_actual = stock_actual - ? "
                        + "WHERE id_producto = ? AND stock_actual >= ?";
                try (PreparedStatement psStock = cn.prepareStatement(stockSql)) {
                    psStock.setInt(1, detalle.getCantidad());
                    psStock.setInt(2, detalle.getProducto().getIdProducto());
                    psStock.setInt(3, detalle.getCantidad());
                    int filas = psStock.executeUpdate();
                    if (filas != 1) {
                        throw new SQLException("Stock insuficiente o producto inexistente: "
                                + detalle.getProducto().getNombre());
                    }
                }
            }

            String pagoSql = "INSERT dbo.Pago"
                    + "(id_pedido,metodo_pago,monto,estado_pago,codigo_operacion,observacion)"
                    + " VALUES(?,?,?,?,?,?)";
            try (PreparedStatement ps = cn.prepareStatement(pagoSql)) {
                ps.setInt(1, idPedido);
                ps.setString(2, metodoPago);
                ps.setBigDecimal(3, BigDecimal.valueOf(total));
                ps.setString(4, estadoPago);
                ps.setString(5, "SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                ps.setString(6, "Transacción simulada para demostración académica.");
                ps.executeUpdate();
            }

            cn.commit();
            return idPedido;

        } catch (SQLException | RuntimeException ex) {
            cn.rollback();
            if (ex instanceof SQLException) throw (SQLException) ex;
            throw new SQLException("No se pudo registrar la compra: " + ex.getMessage(), ex);
        } finally {
            try {
                cn.setAutoCommit(autoCommitOriginal);
            } catch (SQLException ex) {
                // No ocultar el resultado original; la conexión se reabrirá si queda inutilizable.
                ex.printStackTrace();
            }
        }
    }

    private void agregar(List<String> columnas, List<Object> valores,
            String columna, Object valor) {
        columnas.add(columna);
        valores.add(valor);
    }
}
