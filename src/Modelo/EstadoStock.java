/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Modelo;

/**
 * PATRON STATE - estado del stock de un producto.
 * Para agregar un estado nuevo: crear una clase que implemente esta interfaz
 * y registrarla en EstadoStockFactory. No se toca nada mas.
 */
public interface EstadoStock {

    // Nombre que se muestra en pantalla.
    String getNombre();

    // Mensaje para el usuario.
    String getMensaje();

    // Cada estado decide si le corresponde el stock actual.
    boolean aplica(int stockActual, int stockMinimo);

    // Cada estado decide si permite sacar esa cantidad.
    boolean permiteSalida(int stockActual, int cantidad);
}

