/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Modelo.Producto;
import Singleton.DatabaseSingleton;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockDAO implements IStockDAO {

    private final DatabaseSingleton db = DatabaseSingleton.getInstancia();

    @Override
    public Producto verificarStock(int idProducto) {
        String sql = "{CALL dbo.sp_verificar_stock(?)}";

        try {
            Connection conexion = db.getConexion();

            try (CallableStatement sentencia = conexion.prepareCall(sql)) {
                sentencia.setInt(1, idProducto);

                try (ResultSet rs = sentencia.executeQuery()) {
                    if (rs.next()) {
                        return mapear(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar stock: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Producto> consultarStock() {
        List<Producto> lista = new ArrayList<>();
        String sql = "{CALL dbo.sp_consultar_stock}";

        try {
            Connection conexion = db.getConexion();

            try (CallableStatement sentencia = conexion.prepareCall(sql);
                 ResultSet rs = sentencia.executeQuery()) {

                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar stock: " + e.getMessage());
        }
        return lista;
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setCodigoBarras(rs.getString("codigo_barras"));
        p.setNombre(rs.getString("nombre"));
        p.setPrecioVenta(rs.getDouble("precio_venta"));
        p.setStockMinimo(rs.getInt("stock_minimo"));
        p.setStockActual(rs.getInt("stock_actual"));
        p.setCategoria(rs.getString("categoria"));
        return p;
    }
}
