package state;

import model.Pedido;

public class EstadoEnviado implements EstadoPedido {

    @Override
    public String getNombre() {
        return "ENVIADO";
    }

    @Override
    public void pagar(Pedido pedido) {
        throw new TransicionEstadoException("El pedido ya fue pagado y está ENVIADO.");
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new TransicionEstadoException("El pedido ya fue preparado y está ENVIADO.");
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new TransicionEstadoException("El pedido ya se encuentra ENVIADO.");
    }

    @Override
    public void entregar(Pedido pedido) {
        validarPedido(pedido);
        pedido.setEstado(new EstadoEntregado());
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new TransicionEstadoException("No se puede cancelar un pedido que ya fue ENVIADO.");
    }

    @Override
    public void validarCambioEstrategia(Pedido pedido) {
        throw new TransicionEstadoException("No se puede cambiar la estrategia de envío de un pedido ENVIADO.");
    }

    @Override
    public void validarModificacionAdministrativa(Pedido pedido) {
        throw new TransicionEstadoException("No se permiten modificaciones administrativas ni deshacer cambios una vez ENVIADO.");
    }

    private void validarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
    }
}