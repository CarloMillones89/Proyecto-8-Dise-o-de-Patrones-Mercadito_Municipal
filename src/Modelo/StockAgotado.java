/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

public class StockAgotado implements EstadoStock {

    @Override
    public String getNombre() { return "AGOTADO"; }

    @Override
    public String getMensaje() { return "Producto agotado: no se puede vender."; }

    @Override
    public boolean aplica(int stockActual, int stockMinimo) {
        return stockActual <= 0;
    }

    @Override
    public boolean permiteSalida(int stockActual, int cantidad) {
        return false;
    }
}

