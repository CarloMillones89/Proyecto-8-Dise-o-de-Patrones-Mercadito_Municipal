/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package DAO;

import Modelo.Producto;
import java.util.List;

public interface IStockDAO {
    Producto verificarStock(int idProducto);   // null si no existe
    List<Producto> consultarStock();           // todos, incluso agotados
}

