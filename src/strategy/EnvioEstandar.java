package strategy;

public class EnvioEstandar implements EstrategiaEnvio {
    private final double tarifaBase;
    private final double costoPorKg;

    public EnvioEstandar(double tarifaBase, double costoPorKg) {
        if (tarifaBase < 0 || costoPorKg < 0) {
            throw new IllegalArgumentException("Las tarifas del envío estándar no pueden ser negativas.");
        }
        this.tarifaBase = tarifaBase;
        this.costoPorKg = costoPorKg;
    }

    @Override
    public double calcularCosto(double pesoKg, String zonaDestino) {
        if (pesoKg < 0) {
            throw new IllegalArgumentException("El peso no puede ser negativo.");
        }
        return tarifaBase + (pesoKg * costoPorKg);
    }
}