package command;

import java.util.ArrayDeque;
import java.util.Deque;

public class GestorComandosPedido {
    private final Deque<PedidoCommand> historial = new ArrayDeque<>();

    public void ejecutarComando(PedidoCommand comando) {
        if (comando == null) {
            throw new IllegalArgumentException("El comando no puede ser nulo.");
        }
        comando.ejecutar();
        historial.push(comando);
    }

    public void deshacerUltimo() {
        if (historial.isEmpty()) {
            throw new IllegalStateException("No hay comandos en el historial para deshacer.");
        }
        PedidoCommand ultimoComando = historial.peek();
        ultimoComando.deshacer();
        historial.pop();
    }

    public boolean puedeDeshacer() {
        return !historial.isEmpty();
    }

    public int cantidadEnHistorial() {
        return historial.size();
    }
}
