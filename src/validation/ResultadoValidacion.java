package validation;

public class ResultadoValidacion {
    private final boolean valido;
    private final String motivoRechazo;

    private ResultadoValidacion(boolean valido, String motivoRechazo) {
        this.valido = valido;
        this.motivoRechazo = motivoRechazo;
    }

    public static ResultadoValidacion aceptado() {
        return new ResultadoValidacion(true, null);
    }

    public static ResultadoValidacion rechazado(String motivoRechazo) {
        return new ResultadoValidacion(false, motivoRechazo);
    }

    public boolean esValido() {
        return valido;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }
}