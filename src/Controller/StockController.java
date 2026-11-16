/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import DAO.IStockDAO;
import DAO.ProductoDAO;
import DAO.StockDAO;
import Modelo.Producto;
import java.util.List;

public class StockController {

    private final IStockDAO stockDAO = new StockDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    // RF-01: verificar stock (devuelve el producto con su estado)
    public Producto verificarStock(int idProducto) {
        if (idProducto <= 0) {
            return null;
        }
        return stockDAO.verificarStock(idProducto);
    }

    public List<Producto> listarStock() {
        return stockDAO.consultarStock();
    }

    // Lo puede usar cualquier otro modulo (ej. CompraFacade) antes de cobrar.
    public boolean puedeVender(int idProducto, int cantidad) {
        Producto p = verificarStock(idProducto);
        return p != null && p.permiteSalida(cantidad);
    }

    // RF-02: ingresar stock. Devuelve el mensaje para mostrar en la vista.
    public String ingresarStock(int idProducto, int cantidad, double precioCompra) {
        if (cantidad <= 0 || precioCompra <= 0) {
            return "La cantidad y el precio de compra deben ser mayores a cero.";
        }
        if (verificarStock(idProducto) == null) {
            return "El producto no existe.";
        }
        if (!productoDAO.ingresarStock(idProducto, cantidad, precioCompra)) {
            return "No se pudo ingresar el stock.";
        }
        return "Stock ingresado. Estado actual: " + verificarStock(idProducto).getNombreEstado();
    }

    // RF-02: retirar stock. El ESTADO decide si se permite.
    public String retirarStock(int idProducto, int cantidad) {
        Producto p = verificarStock(idProducto);

        if (p == null) {
            return "El producto no existe.";
        }
        if (!p.permiteSalida(cantidad)) {
            return "Salida no permitida (" + p.getNombreEstado()
                    + "). Disponible: " + p.getStockActual();
        }
        if (!productoDAO.procesarVenta(idProducto, cantidad)) {
            return "No se pudo registrar la salida.";
        }

        Producto actualizado = verificarStock(idProducto);
        return "Salida registrada. Estado actual: " + actualizado.getNombreEstado()
                + " - " + actualizado.getMensajeEstado();
    }
}

