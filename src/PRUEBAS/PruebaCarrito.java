/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package PRUEBAS;

import Modelo.CarritoCompra;
import Modelo.Producto;

/**
 *
 * @author Carlo
 */
public class PruebaCarrito {
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
         System.out.println("==============================");
        System.out.println("    PRUEBA DEL CARRITO");
        System.out.println("==============================");

        CarritoCompra carrito = new CarritoCompra();

        Producto arroz = new Producto(
                1, "10001", "Arroz", 4.50, 20, "Abarrotes"
        );

        Producto azucar = new Producto(
                2, "10002", "Azúcar", 4.00, 15, "Abarrotes"
        );
        // Agregar productos
        carrito.agregarProducto(arroz, 2);
        carrito.agregarProducto(azucar, 1);
        // Agregar nuevamente arroz
        carrito.agregarProducto(arroz, 1);
        System.out.println("\nPRODUCTOS DEL CARRITO:");
        carrito.obtenerProductos().forEach(detalle -> {

            System.out.println(
                    detalle.getProducto().getNombre()
                    + " | Cantidad: " + detalle.getCantidad()
                    + " | Subtotal: S/ "
                    + detalle.calcularSubtotal()
            );
        });

        System.out.println(
                "\nTotal: S/ " + carrito.calcularTotal()
        );

        // Eliminar azúcar
        carrito.eliminarProducto(2);

        System.out.println(
                "\nTotal después de eliminar azúcar: S/ "
                + carrito.calcularTotal()
        );

        System.out.println("\n¿Carrito vacío? "
                + carrito.estaVacio());

        System.out.println("\nPRUEBA FINALIZADA");
    }
    
}
