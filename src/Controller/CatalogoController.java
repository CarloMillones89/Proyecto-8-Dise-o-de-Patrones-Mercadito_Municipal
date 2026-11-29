/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;
import Modelo.CarritoCompra;
import Modelo.DetalleCarrito;
import Modelo.Producto;
import java.util.List;
/**
 *
 * @author Carlo
 */
public class CatalogoController {
    private final CarritoCompra carrito;

    public CatalogoController() {
        carrito = new CarritoCompra();
    }

    public void agregarAlCarrito(Producto producto, int cantidad) {
        carrito.agregarProducto(producto, cantidad);
    }

    public void eliminarDelCarrito(int idProducto) {
        carrito.eliminarProducto(idProducto);
    }

    public void modificarCantidad(int idProducto, int cantidad) {
        carrito.modificarCantidad(idProducto, cantidad);
    }

    public List<DetalleCarrito> obtenerProductosCarrito() {
        return carrito.obtenerProductos();
    }

    public double obtenerTotal() {
        return carrito.calcularTotal();
    }

    public int obtenerCantidadProductos() {
        return carrito.cantidadProductos();
    }

    public boolean carritoEstaVacio() {
        return carrito.estaVacio();
    }

    public void vaciarCarrito() {
        carrito.vaciarCarrito();
    }
}
