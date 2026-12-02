package validation;

import model.Pedido;

public abstract class ValidadorPedido {
    private ValidadorPedido siguiente;

    public ValidadorPedido enlazarSiguiente(ValidadorPedido siguiente) {
        this.siguiente = siguiente;
        return siguiente;
    }

    public ResultadoValidacion validar(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido a validar no puede ser nulo.");
        }

        ResultadoValidacion resultadoActual = comprobar(pedido);
        if (!resultadoActual.esValido()) {
            pedido.registrarRechazoValidacion(resultadoActual.getMotivoRechazo());
            return resultadoActual;
        }

        if (siguiente == null) {
            pedido.registrarValidacionAprobada();
            return ResultadoValidacion.aceptado();
        }

        return siguiente.validar(pedido);
    }

    protected abstract ResultadoValidacion comprobar(Pedido pedido);
}