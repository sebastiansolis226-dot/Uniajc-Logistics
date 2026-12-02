package state;

import model.Pedido;

public class EstadoEnPreparacion implements EstadoPedido {

    @Override
    public String getNombre() {
        return "EN_PREPARACION";
    }

    @Override
    public void pagar(Pedido pedido) {
        throw new TransicionEstadoException("El pedido ya fue pagado y está EN_PREPARACION.");
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new TransicionEstadoException("El pedido ya se encuentra EN_PREPARACION.");
    }

    @Override
    public void enviar(Pedido pedido) {
        validarPedido(pedido);
        pedido.setEstado(new EstadoEnviado());
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede entregar un pedido EN_PREPARACION sin haberlo enviado.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        validarPedido(pedido);
        pedido.setEstado(new EstadoCancelado());
    }

    @Override
    public void validarCambioEstrategia(Pedido pedido) {
        throw new TransicionEstadoException("No se puede cambiar la estrategia de envío en estado EN_PREPARACION.");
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
