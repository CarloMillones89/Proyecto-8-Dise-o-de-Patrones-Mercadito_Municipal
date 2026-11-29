/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author Carlo
 */
public class DetalleCarrito {
    private Producto producto;
    private int cantidad;

    public DetalleCarrito(Producto producto, int cantidad) {

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser nulo."
            );
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }

        if (cantidad > producto.getStockActual()) {
            throw new IllegalArgumentException(
                    "La cantidad supera el stock disponible."
            );
        }

        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }

        if (cantidad > producto.getStockActual()) {
            throw new IllegalArgumentException(
                    "La cantidad supera el stock disponible."
            );
        }

        this.cantidad = cantidad;
    }

    public double calcularSubtotal() {
        return producto.getPrecioVenta() * cantidad;
    }
}
