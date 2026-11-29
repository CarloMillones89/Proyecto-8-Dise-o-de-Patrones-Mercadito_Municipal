/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Carlo
 */
public class CarritoCompra {
    private final List<DetalleCarrito> productos;

    public CarritoCompra() {
        productos = new ArrayList<>();
    }

    // AGREGAR PRODUCTO
    public void agregarProducto(
            Producto producto, int cantidad) {

        if (producto == null) {
            throw new IllegalArgumentException(
                    "Producto no válido."
            );
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }

        for (DetalleCarrito detalle : productos) {

            if (detalle.getProducto().getIdProducto()
                    == producto.getIdProducto()) {

                int nuevaCantidad =
                        detalle.getCantidad() + cantidad;

                if (nuevaCantidad > producto.getStockActual()) {
                    throw new IllegalArgumentException(
                            "No existe stock suficiente."
                    );
                }

                detalle.setCantidad(nuevaCantidad);
                return;
            }
        }

        productos.add(
                new DetalleCarrito(producto, cantidad)
        );
    }

    // ELIMINAR PRODUCTO
    public void eliminarProducto(int idProducto) {

        productos.removeIf(detalle ->
                detalle.getProducto().getIdProducto()
                == idProducto
        );
    }

    // MODIFICAR CANTIDAD
    public void modificarCantidad(
            int idProducto, int cantidad) {

        if (cantidad <= 0) {
            eliminarProducto(idProducto);
            return;
        }

        for (DetalleCarrito detalle : productos) {

            if (detalle.getProducto().getIdProducto()
                    == idProducto) {

                detalle.setCantidad(cantidad);
                return;
            }
        }

        throw new IllegalArgumentException(
                "El producto no se encuentra en el carrito."
        );
    }

    // CALCULAR TOTAL
    public double calcularTotal() {

        double total = 0;

        for (DetalleCarrito detalle : productos) {
            total += detalle.calcularSubtotal();
        }

        return total;
    }

    // OBTENER PRODUCTOS
    public List<DetalleCarrito> obtenerProductos() {
        return new ArrayList<>(productos);
    }

    // CONTAR PRODUCTOS DIFERENTES
    public int cantidadProductos() {
        return productos.size();
    }

    // VACIAR CARRITO
    public void vaciarCarrito() {
        productos.clear();
    }

    // VERIFICAR SI ESTA VACIO
    public boolean estaVacio() {
        return productos.isEmpty();
    }
}
