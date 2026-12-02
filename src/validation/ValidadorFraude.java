package validation;

import model.Pedido;

public class ValidadorFraude extends ValidadorPedido {
    private final double umbralSospechoso;

    public ValidadorFraude(double umbralSospechoso) {
        if (umbralSospechoso < 0) {
            throw new IllegalArgumentException("El umbral sospechoso no puede ser negativo.");
        }
        this.umbralSospechoso = umbralSospechoso;
    }

    @Override
    protected ResultadoValidacion comprobar(Pedido pedido) {
        double monto = pedido.calcularTotal();
        if (monto > umbralSospechoso && !pedido.isTieneHistorialCliente()) {
            return ResultadoValidacion.rechazado(
                "Posible fraude: monto " + monto + " supera el umbral "
                    + umbralSospechoso + " sin historial previo del cliente"
            );
        }
        return ResultadoValidacion.aceptado();
    }
}