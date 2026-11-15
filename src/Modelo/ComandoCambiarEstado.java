package Modelo;

import Controller.PedidoController;

public class ComandoCambiarEstado implements Comando {
    private Pedido pedido;
    private String nuevoEstado;
    private String estadoAnterior;
    private PedidoController controller;

    public ComandoCambiarEstado(Pedido pedido, String nuevoEstado, String estadoAnterior, PedidoController controller) {
        this.pedido = pedido;
        this.nuevoEstado = nuevoEstado;
        this.estadoAnterior = estadoAnterior;
        this.controller = controller;
    }

    @Override
    public void ejecutar() {
        controller.cambiarEstadoPedido(pedido, nuevoEstado);
    }

    public void deshacer() {
        controller.cambiarEstadoPedido(pedido, estadoAnterior);
    }
}