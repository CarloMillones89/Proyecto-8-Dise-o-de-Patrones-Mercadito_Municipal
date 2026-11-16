/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 * @author Carlo Montañez
 */
public class Producto {
    private int idProducto;
    private String codigoBarras;
    private String nombre;
    private double precioVenta;
    private int stockActual;
    private int stockMinimo = 5;          // NUEVO
    private String categoria;

    // NUEVO - PATRON STATE
    private EstadoStock estadoStock = EstadoStockFactory.obtener(0, 5);

    public Producto() {
    }

    public Producto(int idProducto, String codigoBarras, String nombre, double precioVenta, int stockActual, String categoria) {
        this.idProducto = idProducto;
        this.codigoBarras = codigoBarras;
        this.nombre = nombre;
        this.precioVenta = precioVenta;
        this.categoria = categoria;
        setStockActual(stockActual);
    }

    // ===== NUEVO: METODOS DEL PATRON STATE =====
    private void actualizarEstado() {
        this.estadoStock = EstadoStockFactory.obtener(stockActual, stockMinimo);
    }

    public String getNombreEstado() {
        return estadoStock.getNombre();
    }

    public String getMensajeEstado() {
        return estadoStock.getMensaje();
    }

    public boolean permiteSalida(int cantidad) {
        return estadoStock.permiteSalida(stockActual, cantidad);
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
        actualizarEstado();
    }

    // ===== getters / setters originales =====
    public int getIdProducto() { return idProducto; }
    public String getCodigoBarras() { return codigoBarras; }
    public String getNombre() { return nombre; }
    public double getPrecioVenta() { return precioVenta; }
    public int getStockActual() { return stockActual; }
    public String getCategoria() { return categoria; }

    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setPrecioVenta(double precioVenta) { this.precioVenta = precioVenta; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public void setStockActual(int stockActual) {
        this.stockActual = stockActual;
        actualizarEstado();               // NUEVO: el estado se recalcula solo
    }
}
