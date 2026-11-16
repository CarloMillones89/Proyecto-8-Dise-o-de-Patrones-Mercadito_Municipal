/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

public class StockDisponible implements EstadoStock {

    @Override
    public String getNombre() { return "DISPONIBLE"; }

    @Override
    public String getMensaje() { return "Stock suficiente."; }

    @Override
    public boolean aplica(int stockActual, int stockMinimo) {
        return stockActual > stockMinimo;
    }

    @Override
    public boolean permiteSalida(int stockActual, int cantidad) {
        return cantidad > 0 && cantidad <= stockActual;
    }
}
