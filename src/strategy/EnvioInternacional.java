package strategy;

import java.util.HashMap;
import java.util.Map;

public class EnvioInternacional implements EstrategiaEnvio {
    private final double tarifaZonaPorDefecto;
    private final double recargoArancelario;
    private final double costoPorKg;
    private final Map<String, Double> tarifasPorZona = new HashMap<>();

    public EnvioInternacional(double tarifaZonaPorDefecto, double recargoArancelario, double costoPorKg) {
        if (tarifaZonaPorDefecto < 0 || recargoArancelario < 0 || costoPorKg < 0) {
            throw new IllegalArgumentException("Las tarifas del envío internacional no pueden ser negativas.");
        }
        this.tarifaZonaPorDefecto = tarifaZonaPorDefecto;
        this.recargoArancelario = recargoArancelario;
        this.costoPorKg = costoPorKg;
        registrarTarifasBase();
    }

    private void registrarTarifasBase() {
        tarifasPorZona.put("NORTEAMERICA", 25000.0);
        tarifasPorZona.put("EUROPA", 32000.0);
        tarifasPorZona.put("LATAM", 18000.0);
        tarifasPorZona.put("ASIA", 38000.0);
    }

    public void registrarZona(String zona, double tarifaZona) {
        if (zona != null && !zona.isBlank() && tarifaZona >= 0) {
            tarifasPorZona.put(zona.trim().toUpperCase(), tarifaZona);
        }
    }

    @Override
    public double calcularCosto(double pesoKg, String zonaDestino) {
        if (pesoKg < 0) {
            throw new IllegalArgumentException("El peso no puede ser negativo.");
        }
        String claveZona = (zonaDestino != null) ? zonaDestino.trim().toUpperCase() : "";
        double tarifaZona = tarifasPorZona.getOrDefault(claveZona, tarifaZonaPorDefecto);
        return tarifaZona + recargoArancelario + (pesoKg * costoPorKg);
    }
}