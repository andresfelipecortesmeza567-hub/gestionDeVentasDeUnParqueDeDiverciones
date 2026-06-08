package mvd.modelo;

public class DetalleBoleta {
    private Atraccion atraccion;
    private int cantidadPersonas;
    private boolean incluyeFoto;
    private boolean incluyeComida;
    private double subtotal;

    // Constantes para los precios adicionales
    public static final double PRECIO_FOTO = 5000.0;
    public static final double PRECIO_COMIDA = 12000.0;

    public DetalleBoleta(Atraccion atraccion, int cantidadPersonas, boolean incluyeFoto, boolean incluyeComida) {
        this.atraccion = atraccion;
        this.cantidadPersonas = cantidadPersonas;
        this.incluyeFoto = incluyeFoto;
        this.incluyeComida = incluyeComida;
        calcularSubtotal();
    }

    // Método para calcular el subtotal
    private void calcularSubtotal() {
        double extrasPorPersona = 0;
        if (incluyeFoto) extrasPorPersona += PRECIO_FOTO;
        if (incluyeComida) extrasPorPersona += PRECIO_COMIDA;

        this.subtotal = (atraccion.getPrecioBase() + extrasPorPersona) * cantidadPersonas;
    }

    // Getters
    public Atraccion getAtraccion() { return atraccion; }
    public int getCantidadPersonas() { return cantidadPersonas; }
    public boolean isIncluyeFoto() { return incluyeFoto; }
    public boolean isIncluyeComida() { return incluyeComida; }
    public double getSubtotal() { return subtotal; }

    // Para mostrar en la tabla
    public Object[] toTableRow() {
        return new Object[]{
                atraccion.getNombre(),
                cantidadPersonas,
                incluyeFoto ? "Sí" : "No",
                incluyeComida ? "Sí" : "No",
                String.format("$%.0f", subtotal)
        };
    }
}

