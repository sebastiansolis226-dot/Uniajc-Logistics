package observer;

import model.Pedido;

public interface ObservadorPedido {
    void alCambiarEstado(Pedido pedido, String estadoAnterior, String estadoNuevo);
}