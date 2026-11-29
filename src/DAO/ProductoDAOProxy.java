/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;
import Modelo.Producto;
import java.util.Collections;
import java.util.List;
/**
 *
 * @author Carlo
 */
public class ProductoDAOProxy implements IProductoDAO{
    private ProductoDAO productoDAO;
    private final String rol;

    public ProductoDAOProxy(String rol) {
        this.rol = rol;
    }

    private boolean verificarAcceso() {

        return rol != null
                && (rol.equalsIgnoreCase("CLIENTE")
                || rol.equalsIgnoreCase("ADMIN"));
    }

    @Override
    public List<Producto> consultarProductosDisponibles() {

        if (!verificarAcceso()) {

            System.out.println(
                    "PROXY: Acceso denegado al catálogo."
            );

            return Collections.emptyList();
        }

        System.out.println(
                "PROXY: Acceso autorizado para " + rol
        );

        // Crear el DAO solamente cuando existe autorización
        if (productoDAO == null) {
            productoDAO = new ProductoDAO();
        }

        return productoDAO.consultarProductosDisponibles();
    }
}
