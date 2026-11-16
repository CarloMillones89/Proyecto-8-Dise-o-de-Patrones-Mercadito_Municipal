/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.Arrays;
import java.util.List;

/**
 * Lista de estados posibles. Para escalar: agregar la nueva clase aqui.
 * Ejemplo futuro: new StockCritico(), new ProductoDescontinuado()...
 */
public class EstadoStockFactory {

    private static final List<EstadoStock> ESTADOS = Arrays.asList(
            new StockAgotado(),
            new StockBajo(),
            new StockDisponible()
    );

    public static EstadoStock obtener(int stockActual, int stockMinimo) {
        for (EstadoStock estado : ESTADOS) {
            if (estado.aplica(stockActual, stockMinimo)) {
                return estado;
            }
        }
        return new StockAgotado(); // valor de seguridad
    }
}

