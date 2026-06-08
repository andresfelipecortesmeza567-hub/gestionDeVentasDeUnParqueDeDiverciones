package mvd.modelo;

import java.util.ArrayList;
import java.util.stream.Collectors;

public class CompraParque {
    private String nombreCliente;
    private String fechaHora;
    private double totalCompra;
    private ArrayList<DetalleBoleta> detalles;

    public CompraParque(String nombreCliente, String fechaHora, ArrayList<DetalleBoleta> detalles) {
        this.nombreCliente = nombreCliente;
        this.fechaHora = fechaHora;
        this.detalles = detalles;
        this.totalCompra = calcularTotal();
    }

    private double calcularTotal() {
        double total = 0;
        for (DetalleBoleta d : detalles) {
            total += d.getSubtotal();
        }
        return total;
    }

    // Este método es crucial para el formato solicitado en el archivo:
    public String formatearParaArchivo() {
        String detallesFormato = detalles.stream()
                .map(d -> d.getAtraccion().getNombre() + ":" + d.getCantidadPersonas())
                .collect(Collectors.joining(" | "));

        return nombreCliente + " | " + fechaHora + " | " + totalCompra + " | " + detallesFormato;
    }

    // Getters
    public String getNombreCliente() { return nombreCliente; }
    public String getFechaHora() { return fechaHora; }
    public double getTotalCompra() { return totalCompra; }
    public ArrayList<DetalleBoleta> getDetalles() { return detalles; }
}