import command.AplicarDescuentoCommand;
import command.CambiarDireccionCommand;
import command.GestorComandosPedido;
import model.Pedido;
import observer.BodegaListener;
import observer.NotificadorCliente;
import observer.RegistradorAuditoria;
import state.TransicionEstadoException;
import strategy.EnvioEstandar;
import strategy.EnvioExpress;
import strategy.EnvioInternacional;
import strategy.EstrategiaEnvio;
import validation.ResultadoValidacion;
import validation.ValidadorCobertura;
import validation.ValidadorFraude;
import validation.ValidadorPedido;
import validation.ValidadorStock;

public class PruebasLogistica {

    private static int pasadas = 0;
    private static int fallidas = 0;

    private static class EnvioRetiroPunto implements EstrategiaEnvio {
        private final double tarifaFijaPunto;

        public EnvioRetiroPunto(double tarifaFijaPunto) {
            this.tarifaFijaPunto = tarifaFijaPunto;
        }

        @Override
        public double calcularCosto(double pesoKg, String zonaDestino) {
            return tarifaFijaPunto;
        }
    }

    public static void main(String[] args) {
        prueba1_RechazoPorFaltaDeStock();
        prueba2_RechazoPorFraudeSinHistorial();
        prueba3_RechazoPorFaltaDeCobertura();
        prueba4_NoPermitePrepararSiNoEstaPagado();
        prueba5_NoPermiteCancelarSiYaFueEnviado();
        prueba6_EstadoEntregadoEsTerminal();
        prueba7_CambioDinamicoDeEstrategiaYOcp();
        prueba8_BodegaListenerSoloReaccionaEnPagado();
        prueba9_ComandosYDeshacerAntesDeEnviar();
        prueba10_BloqueoModificacionYDeshacerEnEnviado();
        prueba11_EnvioInternacionalUsaZonaDestino();

        System.out.println("\nResumen: " + pasadas + " aprobadas, " + fallidas + " fallidas.");
    }

    private static Pedido crearPedidoBase(
            double subtotal,
            double pesoKg,
            String zona,
            boolean historial,
            boolean cobertura,
            int stock,
            int cantidad,
            EstrategiaEnvio estrategia
    ) {
        return new Pedido(
                "PED-TEST",
                subtotal,
                pesoKg,
                zona,
                "Carrera 15 # 20-30",
                historial,
                cobertura,
                stock,
                cantidad,
                estrategia
        );
    }

    private static ValidadorPedido crearCadenaEstandar() {
        ValidadorPedido cadena = new ValidadorStock();
        cadena.enlazarSiguiente(new ValidadorFraude(200000.0))
              .enlazarSiguiente(new ValidadorCobertura());
        return cadena;
    }

    private static void verificar(String nombrePrueba, boolean condicion) {
        if (condicion) {
            pasadas++;
            System.out.println("[PASS] " + nombrePrueba);
        } else {
            fallidas++;
            System.out.println("[FAIL] " + nombrePrueba);
        }
    }

    private static void prueba1_RechazoPorFaltaDeStock() {
        Pedido pedido = crearPedidoBase(
                80000.0, 2.0, "NORTE", true, true,
                1, 5, new EnvioEstandar(5000.0, 1000.0)
        );
        ResultadoValidacion res = crearCadenaEstandar().validar(pedido);
        verificar("1. Rechazo por falta de stock", !res.esValido() && pedido.getMotivoRechazoValidacion() != null);
    }

    private static void prueba2_RechazoPorFraudeSinHistorial() {
        Pedido pedido = crearPedidoBase(
                350000.0, 2.0, "NORTE", false, true,
                10, 1, new EnvioEstandar(5000.0, 1000.0)
        );
        ResultadoValidacion res = crearCadenaEstandar().validar(pedido);
        verificar("2. Rechazo por fraude (monto alto sin historial)", !res.esValido());
    }

    private static void prueba3_RechazoPorFaltaDeCobertura() {
        Pedido pedido = crearPedidoBase(
                90000.0, 2.0, "REMOTA", true, false,
                10, 1, new EnvioEstandar(5000.0, 1000.0)
        );
        ResultadoValidacion res = crearCadenaEstandar().validar(pedido);
        verificar("3. Rechazo por falta de cobertura", !res.esValido());
    }

    private static void prueba4_NoPermitePrepararSiNoEstaPagado() {
        Pedido pedido = crearPedidoBase(
                100000.0, 2.0, "CENTRO", true, true,
                10, 1, new EnvioEstandar(5000.0, 1000.0)
        );
        boolean lanzoExcepcion = false;
        try {
            pedido.preparar();
        } catch (TransicionEstadoException ex) {
            lanzoExcepcion = true;
        }
        verificar("4. Transición inválida: preparar sin estar PAGADO", lanzoExcepcion);
    }

    private static void prueba5_NoPermiteCancelarSiYaFueEnviado() {
        Pedido pedido = crearPedidoBase(
                100000.0, 2.0, "CENTRO", true, true,
                10, 1, new EnvioEstandar(5000.0, 1000.0)
        );
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        boolean lanzoExcepcion = false;
        try {
            pedido.cancelar();
        } catch (TransicionEstadoException ex) {
            lanzoExcepcion = true;
        }
        verificar("5. Transición inválida: cancelar un pedido ENVIADO", lanzoExcepcion);
    }

    private static void prueba6_EstadoEntregadoEsTerminal() {
        Pedido pedido = crearPedidoBase(
                100000.0, 2.0, "CENTRO", true, true,
                10, 1, new EnvioEstandar(5000.0, 1000.0)
        );
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();

        boolean lanzoExcepcion = false;
        try {
            pedido.enviar();
        } catch (TransicionEstadoException ex) {
            lanzoExcepcion = true;
        }
        verificar("6. Estado ENTREGADO es terminal", lanzoExcepcion && "ENTREGADO".equals(pedido.getNombreEstado()));
    }

    private static void prueba7_CambioDinamicoDeEstrategiaYOcp() {
        EstrategiaEnvio estrategiaEstandar = new EnvioEstandar(6000.0, 1000.0);
        EstrategiaEnvio estrategiaExpress = new EnvioExpress(6000.0, 4000.0, 1000.0);
        EstrategiaEnvio estrategiaRetiroPuntoOcp = new EnvioRetiroPunto(3000.0);

        Pedido pedido = crearPedidoBase(
                100000.0, 2.0, "SUR", true, true,
                10, 1, estrategiaEstandar
        );
        double totalEstandar = pedido.calcularTotal();

        pedido.cambiarEstrategiaEnvio(estrategiaExpress);
        double totalExpress = pedido.calcularTotal();

        pedido.cambiarEstrategiaEnvio(estrategiaRetiroPuntoOcp);
        double totalRetiro = pedido.calcularTotal();

        verificar("7. Cambio dinámico de estrategia y OCP", totalExpress > totalEstandar && totalRetiro == 103000.0);
    }

    private static void prueba8_BodegaListenerSoloReaccionaEnPagado() {
        Pedido pedido = crearPedidoBase(
                100000.0, 4.0, "NORTE", true, true,
                10, 2, new EnvioEstandar(7000.0, 1000.0)
        );
        NotificadorCliente cliente = new NotificadorCliente();
        RegistradorAuditoria auditoria = new RegistradorAuditoria();
        BodegaListener bodega = new BodegaListener();

        pedido.agregarObservador(cliente);
        pedido.agregarObservador(auditoria);
        pedido.agregarObservador(bodega);

        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();

        boolean tieneTimestamp = !auditoria.getRegistros().isEmpty()
                && auditoria.getRegistros().get(0).contains("FechaHora=");

        boolean ok = bodega.getOrdenesAlistamiento().size() == 1
                && cliente.getMensajesEnviados().size() == 4
                && auditoria.getRegistros().size() == 4
                && tieneTimestamp;

        verificar("8. BodegaListener solo en PAGADO y observadores notificados", ok);
    }

    private static void prueba9_ComandosYDeshacerAntesDeEnviar() {
        Pedido pedido = crearPedidoBase(
                100000.0, 2.0, "NORTE", true, true,
                10, 1, new EnvioEstandar(5000.0, 1000.0)
        );
        pedido.pagar();
        pedido.preparar();

        GestorComandosPedido gestor = new GestorComandosPedido();
        gestor.ejecutarComando(new AplicarDescuentoCommand(pedido, 20000.0));
        gestor.ejecutarComando(new CambiarDireccionCommand(pedido, "Calle 80 # 12-34"));

        boolean cambiosAplicados = pedido.getDescuentoAplicado() == 20000.0
                && "Calle 80 # 12-34".equals(pedido.getDireccionEntrega());

        gestor.deshacerUltimo();
        gestor.deshacerUltimo();

        boolean cambiosRevertidos = pedido.getDescuentoAplicado() == 0.0
                && "Carrera 15 # 20-30".equals(pedido.getDireccionEntrega());

        verificar("9. Comandos y undo antes de enviar", cambiosAplicados && cambiosRevertidos);
    }

    private static void prueba10_BloqueoModificacionYDeshacerEnEnviado() {
        Pedido pedido = crearPedidoBase(
                100000.0, 2.0, "NORTE", true, true,
                10, 1, new EnvioEstandar(5000.0, 1000.0)
        );
        GestorComandosPedido gestor = new GestorComandosPedido();
        gestor.ejecutarComando(new AplicarDescuentoCommand(pedido, 10000.0));

        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        boolean bloqueoEjecucion = false;
        try {
            gestor.ejecutarComando(new CambiarDireccionCommand(pedido, "Nueva dirección"));
        } catch (TransicionEstadoException ex) {
            bloqueoEjecucion = true;
        }

        boolean bloqueoDeshacer = false;
        try {
            gestor.deshacerUltimo();
        } catch (TransicionEstadoException ex) {
            bloqueoDeshacer = true;
        }

        verificar("10. Bloqueo de comandos y undo en ENVIADO", bloqueoEjecucion && bloqueoDeshacer);
    }

    private static void prueba11_EnvioInternacionalUsaZonaDestino() {
        EstrategiaEnvio internacional = new EnvioInternacional(10000.0, 5000.0, 2000.0);
        double costoLatam = internacional.calcularCosto(2.0, "LATAM");
        double costoEuropa = internacional.calcularCosto(2.0, "EUROPA");

        verificar("11. EnvioInternacional calcula según zona destino", costoEuropa > costoLatam);
    }
}