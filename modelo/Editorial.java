package modelo;

public class Editorial {
    private int id;
    private String nombre;
    private String contacto;
    private double presupuesto;

    public Editorial(int id, String nombre, String contacto, double presupuesto) {
        this.id = id;
        this.nombre = nombre;
        this.contacto = contacto;
        this.presupuesto = presupuesto;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getContacto() { return contacto; }
    public double getPresupuesto() { return presupuesto; }

    @Override
    public String toString() {
        return String.format("Editorial{id=%d, nombre='%s', contacto='%s', presupuesto=%.2f}",
                id, nombre, contacto, presupuesto);
    }
}
