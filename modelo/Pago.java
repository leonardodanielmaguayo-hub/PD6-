package modelo;

public class Pago {
    private int id;
    private int reservaId;
    private int editorialId;
    private double montoAbono;
    private String fechaPago;
    private int mesPago;
    private String concepto;

    public Pago(int id, int reservaId, int editorialId, double montoAbono,
                String fechaPago, int mesPago, String concepto) {
        this.id = id;
        this.reservaId = reservaId;
        this.editorialId = editorialId;
        this.montoAbono = montoAbono;
        this.fechaPago = fechaPago;
        this.mesPago = mesPago;
        this.concepto = concepto;
    }

    public int getId() { return id; }
    public int getReservaId() { return reservaId; }
    public int getEditorialId() { return editorialId; }
    public double getMontoAbono() { return montoAbono; }
    public String getFechaPago() { return fechaPago; }
    public int getMesPago() { return mesPago; }
    public String getConcepto() { return concepto; }

    @Override
    public String toString() {
        return String.format("Pago{id=%d, reservaId=%d, editorialId=%d, abono=%.2f, fecha='%s', "
                + "mes=%d, concepto='%s'}", id, reservaId, editorialId, montoAbono, fechaPago, mesPago, concepto);
    }
}
