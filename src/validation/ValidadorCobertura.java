package validation;

import model.Pedido;

public class ValidadorCobertura extends ValidadorPedido {

    @Override
    protected ResultadoValidacion comprobar(Pedido pedido) {
        if (!pedido.isTieneCoberturaLogistica()) {
            return ResultadoValidacion.rechazado(
                "Sin cobertura logística para la zona destino: " + pedido.getZonaDestino()
            );
        }
        return ResultadoValidacion.aceptado();
    }
}
