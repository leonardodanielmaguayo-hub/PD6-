package controlador;

import modelo.Editorial;
import modelo.EstadoStand;
import modelo.Mensaje;
import modelo.Observer;
import modelo.Pago;
import modelo.Reserva;
import modelo.Stand;
import modelo.SujetoObservado;
import persistencia.EditorialDAO;
import persistencia.PagoDAO;
import persistencia.ReservaDAO;
import persistencia.StandDAO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class SistemaController {
    private final ConexionBD conexionBD;
    private final EditorialDAO editorialDAO = new EditorialDAO();
    private final StandDAO standDAO = new StandDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final PagoDAO pagoDAO = new PagoDAO();
    private final SujetoObservado sujeto = new SujetoObservado();
    private final List<Mensaje> mensajes = new CopyOnWriteArrayList<>();

    public SistemaController(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
        sujeto.suscribir(mensajes::add);
    }

    public void suscribirObservador(Observer observador) {
        sujeto.suscribir(observador);
    }

    public void cargarDatosIniciales() throws SQLException {
        ejecutarTransaccion(conexion -> {
            if (editorialDAO.listar(conexion).isEmpty()) {
                editorialDAO.insertar(conexion, new Editorial(editorialDAO.siguienteId(conexion),
                        "UADY", "contacto@uady.mx", 100000.00));
                editorialDAO.insertar(conexion, new Editorial(editorialDAO.siguienteId(conexion),
                        "Larousse", "contacto@larousse.com.mx", 120000.00));
                editorialDAO.insertar(conexion, new Editorial(editorialDAO.siguienteId(conexion),
                        "SEP", "contacto@sep.gob.mx", 150000.00));
            }
            if (standDAO.listar(conexion).isEmpty()) {
                standDAO.insertar(conexion, new Stand(standDAO.siguienteId(conexion),
                        "S-01", "Pabellón A", 5000.00, 12.0, EstadoStand.DISPONIBLE));
                standDAO.insertar(conexion, new Stand(standDAO.siguienteId(conexion),
                        "S-02", "Pabellón B", 6500.00, 15.0, EstadoStand.DISPONIBLE));
                standDAO.insertar(conexion, new Stand(standDAO.siguienteId(conexion),
                        "S-03", "Pabellón C", 8000.00, 20.0, EstadoStand.DISPONIBLE));
            }
            return null;
        });
    }

    public List<Editorial> listarEditoriales() throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion()) {
            return editorialDAO.listar(conexion);
        }
    }

    public Editorial registrarEditorial(String nombre, String contacto, double presupuesto) throws SQLException {
        validarTexto(nombre, "El nombre");
        validarTexto(contacto, "El contacto");
        if (!Double.isFinite(presupuesto) || presupuesto < 0) {
            throw new IllegalArgumentException("El presupuesto debe ser un número no negativo.");
        }
        return ejecutarTransaccion(conexion -> {
            if (editorialDAO.existeNombre(conexion, nombre.trim())) {
                throw new IllegalArgumentException("Ya existe una editorial con ese nombre.");
            }
            Editorial editorial = new Editorial(editorialDAO.siguienteId(conexion), nombre.trim(),
                    contacto.trim(), redondear(presupuesto));
            editorialDAO.insertar(conexion, editorial);
            return editorial;
        });
    }

    public List<Stand> listarStands() throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion()) {
            return standDAO.listar(conexion);
        }
    }

    public void cambiarEstadoStand(int standId, EstadoStand nuevoEstado) throws SQLException {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El estado del stand es obligatorio.");
        }
        String aviso = ejecutarTransaccion(conexion -> {
            Stand stand = standDAO.buscarPorId(conexion, standId);
            if (stand == null) {
                throw new IllegalArgumentException("No existe el stand " + standId + ".");
            }
            if (nuevoEstado == EstadoStand.DISPONIBLE && tieneReservaAbierta(conexion, standId)) {
                throw new IllegalArgumentException(
                        "No se puede liberar un stand que tiene una reservación abierta.");
            }
            EstadoStand anterior = stand.getEstado();
            standDAO.actualizarEstado(conexion, standId, nuevoEstado);
            return "El stand " + stand.getCodigo() + " cambió de " + anterior + " a " + nuevoEstado + ".";
        });
        sujeto.notificar(aviso);
    }

    public Reserva crearReserva(int standId, int editorialId, String fechaVencimiento) throws SQLException {
        LocalDate vencimiento = parsearFecha(fechaVencimiento, "La fecha de vencimiento");
        LocalDate hoy = LocalDate.now();
        if (vencimiento.isBefore(hoy)) {
            throw new IllegalArgumentException("La fecha de vencimiento no puede ser anterior a hoy.");
        }
        Reserva reservaCreada = ejecutarTransaccion(conexion -> {
            Stand stand = standDAO.buscarPorId(conexion, standId);
            if (stand == null) {
                throw new IllegalArgumentException("No existe el stand " + standId + ".");
            }
            if (stand.getEstado() != EstadoStand.DISPONIBLE) {
                throw new IllegalArgumentException("El stand no está disponible.");
            }
            Editorial editorial = editorialDAO.buscarPorId(conexion, editorialId);
            if (editorial == null) {
                throw new IllegalArgumentException("No existe la editorial " + editorialId + ".");
            }
            String fechaReserva = hoy.toString();
            Reserva reserva = new Reserva(reservaDAO.siguienteId(conexion), standId, editorialId,
                    fechaReserva, vencimiento.toString(), stand.getPrecio(), stand.getPrecio(), "ACTIVA");
            reservaDAO.insertar(conexion, reserva);
            standDAO.actualizarEstado(conexion, standId, EstadoStand.RESERVADO);
            return reserva;
        });
        sujeto.notificar("Se creó la reservación " + reservaCreada.getId() + " para la editorial "
                + reservaCreada.getEditorialId() + " el " + reservaCreada.getFechaReserva()
                + "; vence el " + reservaCreada.getFechaVencimiento() + ".");
        return reservaCreada;
    }

    public List<Reserva> listarReservas() throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion()) {
            return reservaDAO.listar(conexion);
        }
    }

    public void cerrarReserva(int reservaId) throws SQLException {
        String aviso = ejecutarTransaccion(conexion -> {
            Reserva reserva = reservaDAO.buscarPorId(conexion, reservaId);
            if (reserva == null) {
                throw new IllegalArgumentException("No existe la reservación " + reservaId + ".");
            }
            if ("CERRADA".equals(reserva.getEstadoReserva())) {
                throw new IllegalArgumentException("La reservación ya está cerrada.");
            }
            reserva.setEstadoReserva("CERRADA");
            reservaDAO.actualizar(conexion, reserva);
            Stand stand = standDAO.buscarPorId(conexion, reserva.getStandId());
            if (stand != null && stand.getEstado() == EstadoStand.RESERVADO) {
                standDAO.actualizarEstado(conexion, stand.getId(), EstadoStand.DISPONIBLE);
            }
            return "Se cerró la reservación " + reservaId + " el " + LocalDate.now() + ".";
        });
        sujeto.notificar(aviso);
    }

    public Pago registrarPago(int reservaId, int editorialId, double monto, String fechaPago, String concepto)
            throws SQLException {
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new IllegalArgumentException("El abono debe ser mayor que cero.");
        }
        validarTexto(concepto, "El concepto");
        LocalDate fecha = parsearFecha(fechaPago, "La fecha de pago");
        double montoRedondeado = redondear(monto);
        Pago pagoRegistrado = ejecutarTransaccion(conexion -> {
            Reserva reserva = reservaDAO.buscarPorId(conexion, reservaId);
            if (reserva == null) {
                throw new IllegalArgumentException("No existe la reservación " + reservaId + ".");
            }
            if (reserva.getEditorialId() != editorialId) {
                throw new IllegalArgumentException("La reservación no pertenece a esa editorial.");
            }
            if ("CERRADA".equals(reserva.getEstadoReserva()) || "PAGADA".equals(reserva.getEstadoReserva())) {
                throw new IllegalArgumentException("La reservación está cerrada o ya fue pagada en su totalidad.");
            }
            LocalDate vencimiento = parsearFecha(reserva.getFechaVencimiento(), "La fecha de vencimiento");
            LocalDate fechaReserva = parsearFecha(reserva.getFechaReserva(), "La fecha de reserva");
            if (fecha.isBefore(fechaReserva)) {
                throw new IllegalArgumentException("La fecha de pago no puede preceder a la reservación.");
            }
            if (fecha.isAfter(vencimiento)) {
                throw new IllegalArgumentException("El pago debe registrarse a más tardar en la fecha de vencimiento "
                        + vencimiento + ".");
            }
            double saldo = redondear(reserva.getSaldoPendiente());
            if (montoRedondeado > saldo) {
                throw new IllegalArgumentException("El abono supera el saldo pendiente de "
                        + String.format("%.2f", saldo) + ".");
            }
            double saldoNuevo = redondear(saldo - montoRedondeado);
            reserva.setSaldoPendiente(saldoNuevo);
            if (saldoNuevo == 0.0) {
                reserva.setEstadoReserva("PAGADA");
            }
            reservaDAO.actualizar(conexion, reserva);
            Pago pago = new Pago(pagoDAO.siguienteId(conexion), reservaId, editorialId, montoRedondeado,
                    fecha.toString(), fecha.getMonthValue(), concepto.trim());
            pagoDAO.insertar(conexion, pago);
            return pago;
        });
        sujeto.notificar(String.format("Se confirmó un abono de %.2f para la reservación %d el %s.",
                pagoRegistrado.getMontoAbono(), reservaId, pagoRegistrado.getFechaPago()));
        return pagoRegistrado;
    }

    public List<Pago> listarPagosPorMes(int mes) throws SQLException {
        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException("El mes debe estar entre 1 y 12.");
        }
        try (Connection conexion = conexionBD.obtenerConexion()) {
            return pagoDAO.listarPorMes(conexion, mes);
        }
    }

    public List<Pago> listarPagosDeReserva(int reservaId, int editorialId) throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion()) {
            Reserva reserva = reservaDAO.buscarPorId(conexion, reservaId);
            if (reserva == null || reserva.getEditorialId() != editorialId) {
                throw new IllegalArgumentException("No se encontró esa reservación para la editorial indicada.");
            }
            return pagoDAO.listarPorReservaYEditorial(conexion, reservaId, editorialId);
        }
    }

    public double totalPagado(List<Pago> pagos) {
        return redondear(pagos.stream().mapToDouble(Pago::getMontoAbono).sum());
    }

    public double obtenerSaldo(int reservaId, int editorialId) throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion()) {
            Reserva reserva = reservaDAO.buscarPorId(conexion, reservaId);
            if (reserva == null || reserva.getEditorialId() != editorialId) {
                throw new IllegalArgumentException("No se encontró esa reservación para la editorial indicada.");
            }
            return reserva.getSaldoPendiente();
        }
    }

    public List<Mensaje> listarMensajes() {
        return List.copyOf(mensajes);
    }

    private boolean tieneReservaAbierta(Connection conexion, int standId) throws SQLException {
        String sql = "SELECT 1 FROM reservas WHERE stand_id = ? AND estado_reserva IN ('ACTIVA', 'PAGADA')";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, standId);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next();
            }
        }
    }

    private LocalDate parsearFecha(String texto, String campo) {
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException(campo + " debe tener formato AAAA-MM-DD.");
        }
    }

    private void validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío.");
        }
    }

    private double redondear(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private <T> T ejecutarTransaccion(Operacion<T> operacion) throws SQLException {
        try (Connection conexion = conexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                T resultado = operacion.ejecutar(conexion);
                conexion.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                try {
                    conexion.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    @FunctionalInterface
    private interface Operacion<T> {
        T ejecutar(Connection conexion) throws SQLException;
    }
}
