import command.AplicarDescuentoCommand;
import command.CambiarDireccionCommand;
import command.GestorComandosPedido;
import model.Pedido;
import observer.BodegaListener;
import observer.NotificadorCliente;
import observer.RegistradorAuditoria;
import strategy.EnvioEstandar;
import strategy.EnvioExpress;
import strategy.EstrategiaEnvio;
import validation.ResultadoValidacion;
import validation.ValidadorCobertura;
import validation.ValidadorFraude;
import validation.ValidadorPedido;
import validation.ValidadorStock;

public class Main {

    public static void main(String[] args) {
        EstrategiaEnvio envioEstandar = new EnvioEstandar(8000.0, 1500.0);
        EstrategiaEnvio envioExpress = new EnvioExpress(8000.0, 5000.0, 1800.0);

        Pedido pedido = new Pedido(
                "PED-101",
                120000.0,
                3.5,
                "SUR",
                "Calle 10 # 5-20",
                true,
                true,
                20,
                2,
                envioEstandar
        );

        NotificadorCliente notificadorCliente = new NotificadorCliente();
        RegistradorAuditoria registradorAuditoria = new RegistradorAuditoria();
        BodegaListener bodegaListener = new BodegaListener();

        pedido.agregarObservador(notificadorCliente);
        pedido.agregarObservador(registradorAuditoria);
        pedido.agregarObservador(bodegaListener);

        // Cambio dinámico de estrategia antes de pagar
        pedido.cambiarEstrategiaEnvio(envioExpress);

        // Comandos administrativos antes del envío (incluyendo undo)
        GestorComandosPedido gestorComandos = new GestorComandosPedido();
        gestorComandos.ejecutarComando(new AplicarDescuentoCommand(pedido, 15000.0));
        gestorComandos.ejecutarComando(new CambiarDireccionCommand(pedido, "Av. Bolívar # 25-40"));
        System.out.println("Dirección temporal antes de undo: " + pedido.getDireccionEntrega());

        gestorComandos.deshacerUltimo();
        System.out.println("Dirección restaurada tras undo: " + pedido.getDireccionEntrega());

        ValidadorPedido cadenaValidacion = new ValidadorStock();
        cadenaValidacion
                .enlazarSiguiente(new ValidadorFraude(250000.0))
                .enlazarSiguiente(new ValidadorCobertura());

        ResultadoValidacion resultado = cadenaValidacion.validar(pedido);
        if (!resultado.esValido()) {
            System.out.println("Pedido rechazado: " + resultado.getMotivoRechazo());
            return;
        }

        System.out.println("Validación aprobada. Total a pagar: $" + pedido.calcularTotal());

        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();

        System.out.println("\n--- Mensajes al cliente ---");
        for (String mensaje : notificadorCliente.getMensajesEnviados()) {
            System.out.println(mensaje);
        }

        System.out.println("\n--- Registros de auditoría ---");
        for (String registro : registradorAuditoria.getRegistros()) {
            System.out.println(registro);
        }

        System.out.println("\n--- Órdenes de bodega ---");
        for (String orden : bodegaListener.getOrdenesAlistamiento()) {
            System.out.println(orden);
        }
    }
}