package observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Pedido;

public class NotificadorCliente implements ObservadorPedido {
    private final List<String> mensajesEnviados = new ArrayList<>();

    @Override
    public void alCambiarEstado(Pedido pedido, String estadoAnterior, String estadoNuevo) {
        if (pedido == null) {
            return;
        }
        String mensaje = "Cliente notificado para pedido " + pedido.getId()
                + ": de " + estadoAnterior + " a " + estadoNuevo
                + " (Destino: " + pedido.getDireccionEntrega() + ")";
        mensajesEnviados.add(mensaje);
    }

    public List<String> getMensajesEnviados() {
        return Collections.unmodifiableList(mensajesEnviados);
    }
}