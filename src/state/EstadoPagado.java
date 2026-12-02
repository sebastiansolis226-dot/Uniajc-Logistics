package state;

import model.Pedido;

public class EstadoPagado implements EstadoPedido {

    @Override
    public String getNombre() {
        return "PAGADO";
    }

    @Override
    public void pagar(Pedido pedido) {
        throw new TransicionEstadoException("El pedido ya se encuentra PAGADO.");
    }

    @Override
    public void preparar(Pedido pedido) {
        validarPedido(pedido);
        pedido.setEstado(new EstadoEnPreparacion());
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede enviar un pedido PAGADO sin haberlo preparado.");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede entregar un pedido PAGADO sin haberlo enviado.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        validarPedido(pedido);
        pedido.setEstado(new EstadoCancelado());
    }

    @Override
    public void validarCambioEstrategia(Pedido pedido) {
        throw new TransicionEstadoException("No se puede cambiar la estrategia de envío después de pagar el pedido.");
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