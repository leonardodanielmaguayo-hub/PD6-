package modelo;

public class Reserva {
    private int id;
    private int standId;
    private int editorialId;
    private String fechaReserva;
    private String fechaVencimiento;
    private double costoTotal;
    private double saldoPendiente;
    private String estadoReserva;

    public Reserva(int id, int standId, int editorialId, String fechaReserva, String fechaVencimiento,
                   double costoTotal, double saldoPendiente, String estadoReserva) {
        this.id = id;
        this.standId = standId;
        this.editorialId = editorialId;
        this.fechaReserva = fechaReserva;
        this.fechaVencimiento = fechaVencimiento;
        this.costoTotal = costoTotal;
        this.saldoPendiente = saldoPendiente;
        this.estadoReserva = estadoReserva;
    }

    public int getId() { return id; }
    public int getStandId() { return standId; }
    public int getEditorialId() { return editorialId; }
    public String getFechaReserva() { return fechaReserva; }
    public String getFechaVencimiento() { return fechaVencimiento; }
    public double getCostoTotal() { return costoTotal; }
    public double getSaldoPendiente() { return saldoPendiente; }
    public String getEstadoReserva() { return estadoReserva; }
    public void setSaldoPendiente(double saldoPendiente) { this.saldoPendiente = saldoPendiente; }
    public void setEstadoReserva(String estadoReserva) { this.estadoReserva = estadoReserva; }

    @Override
    public String toString() {
        return String.format("Reserva{id=%d, standId=%d, editorialId=%d, fechaReserva='%s', "
                        + "fechaVencimiento='%s', costoTotal=%.2f, saldoPendiente=%.2f, estado='%s'}",
                id, standId, editorialId, fechaReserva, fechaVencimiento, costoTotal, saldoPendiente, estadoReserva);
    }
}
