package command;

import model.Pedido;

public class AplicarDescuentoCommand implements PedidoCommand {
    private final Pedido pedido;
    private final double nuevoDescuento;
    private double descuentoAnterior;
    private boolean ejecutado;

    public AplicarDescuentoCommand(Pedido pedido, double nuevoDescuento) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
        if (nuevoDescuento < 0) {
            throw new IllegalArgumentException("El descuento no puede ser negativo.");
        }
        this.pedido = pedido;
        this.nuevoDescuento = nuevoDescuento;
        this.ejecutado = false;
    }

    @Override
    public void ejecutar() {
        pedido.validarModificacionAdministrativa();
        this.descuentoAnterior = pedido.getDescuentoAplicado();
        pedido.setDescuentoAplicado(nuevoDescuento);
        this.ejecutado = true;
    }

    @Override
    public void deshacer() {
        if (!ejecutado) {
            throw new IllegalStateException("No se puede deshacer un comando que no ha sido ejecutado.");
        }
        pedido.validarModificacionAdministrativa();
        pedido.setDescuentoAplicado(descuentoAnterior);
        this.ejecutado = false;
    }
}