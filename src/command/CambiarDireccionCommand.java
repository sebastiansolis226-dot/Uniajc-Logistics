package command;

import model.Pedido;

public class CambiarDireccionCommand implements PedidoCommand {
    private final Pedido pedido;
    private final String nuevaDireccion;
    private String direccionAnterior;
    private boolean ejecutado;

    public CambiarDireccionCommand(Pedido pedido, String nuevaDireccion) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
        if (nuevaDireccion == null || nuevaDireccion.isBlank()) {
            throw new IllegalArgumentException("La nueva dirección no puede estar vacía.");
        }
        this.pedido = pedido;
        this.nuevaDireccion = nuevaDireccion;
        this.ejecutado = false;
    }

    @Override
    public void ejecutar() {
        pedido.validarModificacionAdministrativa();
        this.direccionAnterior = pedido.getDireccionEntrega();
        pedido.setDireccionEntrega(nuevaDireccion);
        this.ejecutado = true;
    }

    @Override
    public void deshacer() {
        if (!ejecutado) {
            throw new IllegalStateException("No se puede deshacer un comando que no ha sido ejecutado.");
        }
        pedido.validarModificacionAdministrativa();
        pedido.setDireccionEntrega(direccionAnterior);
        this.ejecutado = false;
    }
}
