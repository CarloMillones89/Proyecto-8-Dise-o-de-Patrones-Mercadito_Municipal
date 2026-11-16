/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

public class StockBajo implements EstadoStock {

    @Override
    public String getNombre() { return "STOCK BAJO"; }

    @Override
    public String getMensaje() { return "Alerta: stock en nivel minimo, conviene reponer."; }

    @Override
    public boolean aplica(int stockActual, int stockMinimo) {
        return stockActual > 0 && stockActual <= stockMinimo;
    }

    @Override
    public boolean permiteSalida(int stockActual, int cantidad) {
        return cantidad > 0 && cantidad <= stockActual;
    }
}

