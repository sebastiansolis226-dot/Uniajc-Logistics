package state;

import model.Pedido;

public class EstadoCancelado implements EstadoPedido {

    @Override
    public String getNombre() {
        return "CANCELADO";
    }

    @Override
    public void pagar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede pagar un pedido CANCELADO.");
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede preparar un pedido CANCELADO.");
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede enviar un pedido CANCELADO.");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede entregar un pedido CANCELADO.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new TransicionEstadoException("El pedido ya se encuentra CANCELADO.");
    }

    @Override
    public void validarCambioEstrategia(Pedido pedido) {
        throw new TransicionEstadoException("No se puede cambiar la estrategia de envío de un pedido CANCELADO.");
    }

    @Override
    public void validarModificacionAdministrativa(Pedido pedido) {
        throw new TransicionEstadoException("No se permiten modificaciones administrativas en un pedido CANCELADO.");
    }
}