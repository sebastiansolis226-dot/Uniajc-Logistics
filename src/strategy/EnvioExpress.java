package strategy;

public class EnvioExpress implements EstrategiaEnvio {
    private final double tarifaBase;
    private final double recargoPrioridad;
    private final double costoPorKg;

    public EnvioExpress(double tarifaBase, double recargoPrioridad, double costoPorKg) {
        if (tarifaBase < 0 || recargoPrioridad < 0 || costoPorKg < 0) {
            throw new IllegalArgumentException("Las tarifas del envío express no pueden ser negativas.");
        }
        this.tarifaBase = tarifaBase;
        this.recargoPrioridad = recargoPrioridad;
        this.costoPorKg = costoPorKg;
    }

    @Override
    public double calcularCosto(double pesoKg, String zonaDestino) {
        if (pesoKg < 0) {
            throw new IllegalArgumentException("El peso no puede ser negativo.");
        }
        return (tarifaBase * 1.8) + recargoPrioridad + (pesoKg * costoPorKg);
    }
}