package mvd.modelo;

public class Atraccion {
    //atributos
    private String nombre;
    private String categoria;
    private int duracionMinutos;
    private double precioBase;
    private  int edadMinima;
    //contructtor
    public Atraccion(String nombre, String categoria, int duracionMinutos, double precioBase, int edadMinima) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.duracionMinutos = duracionMinutos;
        this.precioBase = precioBase;
        this.edadMinima = edadMinima;
    }
   //geter para mostrar
    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public int getEdadMinima() {
        return edadMinima;
    }
   //set para obtener los datos
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public void setEdadMinima(int edadMinima) {
        this.edadMinima = edadMinima;
    }
    // Sobrescritura de toString para que aparezca correctamente en el JComboBox
    @Override
    public String toString() {
        return this.nombre;
    }
}
