package state;

import model.Pedido;

public class EstadoEntregado implements EstadoPedido {

    @Override
    public String getNombre() {
        return "ENTREGADO";
    }

    @Override
    public void pagar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede pagar un pedido ya ENTREGADO.");
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede preparar un pedido ya ENTREGADO.");
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede enviar un pedido ya ENTREGADO.");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new TransicionEstadoException("El pedido ya se encuentra ENTREGADO.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede cancelar un pedido ya ENTREGADO.");
    }

    @Override
    public void validarCambioEstrategia(Pedido pedido) {
        throw new TransicionEstadoException("El pedido ENTREGADO es terminal y no admite cambios de estrategia.");
    }

    @Override
    public void validarModificacionAdministrativa(Pedido pedido) {
        throw new TransicionEstadoException("El pedido ENTREGADO es terminal y no admite modificaciones administrativas.");
    }
}
