package validation;

import model.Pedido;

public class ValidadorStock extends ValidadorPedido {

    @Override
    protected ResultadoValidacion comprobar(Pedido pedido) {
        if (pedido.getCantidadSolicitada() > pedido.getStockDisponible()) {
            return ResultadoValidacion.rechazado(
                "Stock insuficiente: solicitados " + pedido.getCantidadSolicitada()
                    + ", disponibles " + pedido.getStockDisponible()
            );
        }
        return ResultadoValidacion.aceptado();
    }
}
