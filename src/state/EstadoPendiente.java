package state;

import model.Pedido;

public class EstadoPendiente implements EstadoPedido {

    @Override
    public String getNombre() {
        return "PENDIENTE";
    }

    @Override
    public void pagar(Pedido pedido) {
        validarPedido(pedido);
        pedido.setEstado(new EstadoPagado());
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede preparar un pedido PENDIENTE sin haberlo pagado.");
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede enviar un pedido PENDIENTE.");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede entregar un pedido PENDIENTE.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        validarPedido(pedido);
        pedido.setEstado(new EstadoCancelado());
    }

    @Override
    public void validarCambioEstrategia(Pedido pedido) {
        validarPedido(pedido);
    }

    @Override
    public void validarModificacionAdministrativa(Pedido pedido) {
        validarPedido(pedido);
    }

    private void validarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
    }
}