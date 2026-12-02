package observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Pedido;

public class BodegaListener implements ObservadorPedido {
    private final List<String> ordenesAlistamiento = new ArrayList<>();
    private final Map<String, Runnable> accionesPorEstado = new HashMap<>();
    private Pedido pedidoActual;

    public BodegaListener() {
        accionesPorEstado.put("PAGADO", this::generarOrdenAlistamiento);
    }

    @Override
    public void alCambiarEstado(Pedido pedido, String estadoAnterior, String estadoNuevo) {
        if (pedido == null || estadoNuevo == null) {
            return;
        }
        this.pedidoActual = pedido;
        Runnable accion = accionesPorEstado.get(estadoNuevo);
        if (accion != null) {
            accion.run();
        }
        this.pedidoActual = null;
    }

    private void generarOrdenAlistamiento() {
        String orden = "BODEGA | Orden de alistamiento generada para pedido "
                + pedidoActual.getId()
                + " | Cantidad=" + pedidoActual.getCantidadSolicitada()
                + " | Peso=" + pedidoActual.getPesoKg() + "kg";
        ordenesAlistamiento.add(orden);
    }

    public List<String> getOrdenesAlistamiento() {
        return Collections.unmodifiableList(ordenesAlistamiento);
    }
}
