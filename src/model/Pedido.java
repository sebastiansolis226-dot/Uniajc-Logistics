package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import observer.ObservadorPedido;
import state.EstadoPedido;
import state.EstadoPendiente;
import strategy.EnvioEstandar;
import strategy.EstrategiaEnvio;

public class Pedido {
    private final String id;
    private final double subtotalProductos;
    private final double pesoKg;
    private String zonaDestino;
    private String direccionEntrega;
    private double descuentoAplicado;
    private final boolean tieneHistorialCliente;
    private final boolean tieneCoberturaLogistica;
    private final int stockDisponible;
    private final int cantidadSolicitada;
    private EstrategiaEnvio estrategiaEnvio;
    private EstadoPedido estado;
    private final List<ObservadorPedido> observadores = new ArrayList<>();
    private boolean validacionAprobada;
    private String motivoRechazoValidacion;

    public Pedido(
            String id,
            double subtotalProductos,
            double pesoKg,
            String zonaDestino,
            String direccionEntrega,
            boolean tieneHistorialCliente,
            boolean tieneCoberturaLogistica,
            int stockDisponible,
            int cantidadSolicitada,
            EstrategiaEnvio estrategiaEnvio
    ) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador del pedido es obligatorio.");
        }
        if (subtotalProductos < 0) {
            throw new IllegalArgumentException("El subtotal de productos no puede ser negativo.");
        }
        if (pesoKg < 0) {
            throw new IllegalArgumentException("El peso no puede ser negativo.");
        }
        if (stockDisponible < 0 || cantidadSolicitada <= 0) {
            throw new IllegalArgumentException("Stock o cantidad solicitada no válidos.");
        }
        if (direccionEntrega == null || direccionEntrega.isBlank()) {
            throw new IllegalArgumentException("La dirección de entrega es obligatoria.");
        }

        this.id = id;
        this.subtotalProductos = subtotalProductos;
        this.pesoKg = pesoKg;
        this.zonaDestino = zonaDestino;
        this.direccionEntrega = direccionEntrega;
        this.descuentoAplicado = 0.0;
        this.tieneHistorialCliente = tieneHistorialCliente;
        this.tieneCoberturaLogistica = tieneCoberturaLogistica;
        this.stockDisponible = stockDisponible;
        this.cantidadSolicitada = cantidadSolicitada;
        this.estrategiaEnvio = (estrategiaEnvio != null)
                ? estrategiaEnvio
                : new EnvioEstandar(8000.0, 1500.0);
        this.estado = new EstadoPendiente();
        this.validacionAprobada = false;
        this.motivoRechazoValidacion = null;
    }

    public void agregarObservador(ObservadorPedido observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void quitarObservador(ObservadorPedido observador) {
        observadores.remove(observador);
    }

    public List<ObservadorPedido> getObservadores() {
        return Collections.unmodifiableList(observadores);
    }

    public void registrarValidacionAprobada() {
        this.validacionAprobada = true;
        this.motivoRechazoValidacion = null;
    }

    public void registrarRechazoValidacion(String motivo) {
        this.validacionAprobada = false;
        this.motivoRechazoValidacion = motivo;
    }

    public boolean isValidacionAprobada() {
        return validacionAprobada;
    }

    public String getMotivoRechazoValidacion() {
        return motivoRechazoValidacion;
    }

    public void pagar() {
        estado.pagar(this);
    }

    public void preparar() {
        estado.preparar(this);
    }

    public void enviar() {
        estado.enviar(this);
    }

    public void entregar() {
        estado.entregar(this);
    }

    public void cancelar() {
        estado.cancelar(this);
    }

    public void setEstado(EstadoPedido nuevoEstado) {
        cambiarEstadoInterno(nuevoEstado);
    }

    private void cambiarEstadoInterno(EstadoPedido nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El nuevo estado no puede ser nulo.");
        }
        String estadoAnterior = this.estado.getNombre();
        this.estado = nuevoEstado;
        String estadoNuevo = this.estado.getNombre();
        notificarObservadores(estadoAnterior, estadoNuevo);
    }

    private void notificarObservadores(String estadoAnterior, String estadoNuevo) {
        for (ObservadorPedido observador : observadores) {
            observador.alCambiarEstado(this, estadoAnterior, estadoNuevo);
        }
    }

    public String getNombreEstado() {
        return estado.getNombre();
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void cambiarEstrategiaEnvio(EstrategiaEnvio nuevaEstrategia) {
        if (nuevaEstrategia == null) {
            throw new IllegalArgumentException("La estrategia de envío no puede ser nula.");
        }
        estado.validarCambioEstrategia(this);
        this.estrategiaEnvio = nuevaEstrategia;
    }

    public void validarModificacionAdministrativa() {
        estado.validarModificacionAdministrativa(this);
    }

    public double calcularCostoEnvio() {
        return estrategiaEnvio.calcularCosto(pesoKg, zonaDestino);
    }

    public double calcularTotal() {
        double total = subtotalProductos + calcularCostoEnvio() - descuentoAplicado;
        return Math.max(0.0, total);
    }

    public String getId() {
        return id;
    }

    public double getSubtotalProductos() {
        return subtotalProductos;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public String getZonaDestino() {
        return zonaDestino;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        if (direccionEntrega == null || direccionEntrega.isBlank()) {
            throw new IllegalArgumentException("La dirección de entrega no puede estar vacía.");
        }
        this.direccionEntrega = direccionEntrega;
    }

    public double getDescuentoAplicado() {
        return descuentoAplicado;
    }

    public void setDescuentoAplicado(double descuentoAplicado) {
        if (descuentoAplicado < 0) {
            throw new IllegalArgumentException("El descuento no puede ser negativo.");
        }
        if (descuentoAplicado > subtotalProductos) {
            throw new IllegalArgumentException("El descuento no puede superar el subtotal de productos.");
        }
        this.descuentoAplicado = descuentoAplicado;
    }

    public boolean isTieneHistorialCliente() {
        return tieneHistorialCliente;
    }

    public boolean isTieneCoberturaLogistica() {
        return tieneCoberturaLogistica;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public int getCantidadSolicitada() {
        return cantidadSolicitada;
    }

    public EstrategiaEnvio getEstrategiaEnvio() {
        return estrategiaEnvio;
    }
}