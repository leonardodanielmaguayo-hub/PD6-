package modelo;

public class Stand {
    private int id;
    private String codigo;
    private String ubicacion;
    private double precio;
    private double area;
    private EstadoStand estado;

    public Stand(int id, String codigo, String ubicacion, double precio, double area, EstadoStand estado) {
        this.id = id;
        this.codigo = codigo;
        this.ubicacion = ubicacion;
        this.precio = precio;
        this.area = area;
        this.estado = estado;
    }

    public int getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getUbicacion() { return ubicacion; }
    public double getPrecio() { return precio; }
    public double getArea() { return area; }
    public EstadoStand getEstado() { return estado; }
    public void setEstado(EstadoStand estado) { this.estado = estado; }

    @Override
    public String toString() {
        return String.format("Stand{id=%d, codigo='%s', ubicacion='%s', precio=%.2f, area=%.2f, estado=%s}",
                id, codigo, ubicacion, precio, area, estado);
    }
}
