/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package PRUEBAS;
import Controller.CatalogoController;
import Modelo.Producto;
/**
 *
 * @author Carlo
 */
public class PruebaCatalogoController {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        CatalogoController controller = new CatalogoController();

        Producto arroz = new Producto(
                1, "10001", "Arroz", 4.50, 20, "Abarrotes"
        );

        Producto azucar = new Producto(
                2, "10002", "Azúcar", 4.00, 15, "Abarrotes"
        );

        controller.agregarAlCarrito(arroz, 2);
        controller.agregarAlCarrito(azucar, 1);

        System.out.println("PRODUCTOS EN EL CARRITO:");

        controller.obtenerProductosCarrito().forEach(detalle
                -> System.out.println(
                        detalle.getProducto().getNombre()
                        + " | Cantidad: " + detalle.getCantidad()
                        + " | Subtotal: S/ " + detalle.calcularSubtotal()
                )
        );

        System.out.println("\nTotal: S/ " + controller.obtenerTotal());

        controller.eliminarDelCarrito(2);

        System.out.println(
                "Total después de eliminar azúcar: S/ "
                + controller.obtenerTotal()
        );
    }
    
}
