package observer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Pedido;

public class RegistradorAuditoria implements ObservadorPedido {
    private final List<String> registros = new ArrayList<>();

    @Override
    public void alCambiarEstado(Pedido pedido, String estadoAnterior, String estadoNuevo) {
        if (pedido == null) {
            return;
        }
        String entrada = "AUDITORIA | FechaHora=" + LocalDateTime.now()
                + " | Pedido=" + pedido.getId()
                + " | Transicion=" + estadoAnterior + " -> " + estadoNuevo
                + " | Total=" + pedido.calcularTotal();
        registros.add(entrada);
    }

    public List<String> getRegistros() {
        return Collections.unmodifiableList(registros);
    }
}