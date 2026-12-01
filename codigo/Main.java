package codigo;

import controlador.ConexionBD;
import controlador.SistemaController;
import modelo.Editorial;
import modelo.EstadoStand;
import modelo.Mensaje;
import modelo.Pago;
import modelo.Reserva;
import modelo.Stand;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private final Scanner scanner = new Scanner(System.in);
    private final SistemaController sistema;

    private Main(SistemaController sistema) {
        this.sistema = sistema;
    }

    public static void main(String[] args) {
        ConexionBD conexion = new ConexionBD();
        try {
            conexion.verificarConexion();
            System.out.println("Conexión a la base de datos en la nube exitosa.");
            SistemaController sistema = new SistemaController(conexion);
            sistema.cargarDatosIniciales();
            sistema.suscribirObservador(mensaje -> System.out.println("\n[Notificación] " + mensaje));
            Main main = new Main(sistema);
            main.mostrarEstadoPagosEditoriales();
            main.mostrarSaldosReservaciones();
            main.ejecutarMenu();
        } catch (SQLException | IllegalStateException e) {
            System.err.println("No se pudo iniciar el sistema: " + e.getMessage());
            System.err.println("Configura DB_URL, DB_USER y DB_PASSWORD, y ejecuta database_cloud.sql.");
        }
    }

    private void mostrarEstadoPagosEditoriales() throws SQLException {
        List<Editorial> editoriales = sistema.listarEditoriales();
        List<Reserva> reservas = sistema.listarReservas();

        System.out.println("\n===== ESTADO DE PAGO POR EDITORIAL =====");
        if (editoriales.isEmpty()) {
            System.out.println("No hay editoriales registradas.");
            return;
        }

        for (Editorial editorial : editoriales) {
            double totalPorPagar = 0;
            double saldoPendiente = 0;
            int cantidadReservas = 0;
            for (Reserva reserva : reservas) {
                if (reserva.getEditorialId() == editorial.getId()) {
                    totalPorPagar += reserva.getCostoTotal();
                    saldoPendiente += reserva.getSaldoPendiente();
                    cantidadReservas++;
                }
            }

            if (cantidadReservas == 0) {
                System.out.printf("%s: sin reservaciones.%n", editorial.getNombre());
            } else if (saldoPendiente == 0.0) {
                System.out.printf("%s: pago cubierto (total: %.2f).%n",
                        editorial.getNombre(), totalPorPagar);
            } else {
                System.out.printf("%s: pago pendiente (total: %.2f, falta: %.2f).%n",
                        editorial.getNombre(), totalPorPagar, saldoPendiente);
            }
        }
    }

    private void mostrarSaldosReservaciones() throws SQLException {
        List<Editorial> editoriales = sistema.listarEditoriales();
        List<Reserva> reservas = sistema.listarReservas();

        System.out.println("\n===== SALDOS DE RESERVACIONES =====");
        if (reservas.isEmpty()) {
            System.out.println("No hay reservaciones registradas.");
            return;
        }

        Map<Integer, String> nombresEditoriales = new HashMap<>();
        for (Editorial editorial : editoriales) {
            nombresEditoriales.put(editorial.getId(), editorial.getNombre());
        }

        double totalPorPagar = 0;
        double totalPendiente = 0;
        for (Reserva reserva : reservas) {
            double saldoPendiente = reserva.getSaldoPendiente();
            double total = reserva.getCostoTotal();
            String nombreEditorial = nombresEditoriales.getOrDefault(
                    reserva.getEditorialId(), "Editorial " + reserva.getEditorialId());
            System.out.printf("Reservación %d | %s | Total: %.2f | Pagado: %.2f | Falta: %.2f%n",
                    reserva.getId(), nombreEditorial, total, total - saldoPendiente, saldoPendiente);
            totalPorPagar += total;
            totalPendiente += saldoPendiente;
        }
        System.out.printf("Total de reservaciones: %.2f | Total pendiente: %.2f%n",
                totalPorPagar, totalPendiente);
    }

    private void ejecutarMenu() {
        boolean continuar = true;
        while (continuar) {
            System.out.println("""

                    ===== GESTIÓN DE FERIA EDITORIAL =====
                    1. Consultar editoriales
                    2. Registrar editorial
                    3. Consultar stands
                    4. Cambiar estado de stand
                    5. Crear reservación
                    6. Consultar reservaciones
                    7. Cerrar reservación
                    8. Registrar abono
                    9. Consultar pagos por mes
                    10. Consultar pagos de reservación/editorial
                    11. Ver mensajes del sistema
                    0. Salir
                    """);
            int opcion = leerEntero("Selecciona una opción: ");
            try {
                switch (opcion) {
                    case 1 -> mostrarEditoriales();
                    case 2 -> registrarEditorial();
                    case 3 -> mostrarStands();
                    case 4 -> cambiarEstadoStand();
                    case 5 -> crearReserva();
                    case 6 -> mostrarReservas();
                    case 7 -> cerrarReserva();
                    case 8 -> registrarPago();
                    case 9 -> mostrarPagosDelMes();
                    case 10 -> mostrarPagosDeReserva();
                    case 11 -> mostrarMensajes();
                    case 0 -> continuar = false;
                    default -> System.out.println("Opción no válida.");
                }
            } catch (SQLException | IllegalArgumentException e) {
                System.out.println("Operación no realizada: " + e.getMessage());
            }
        }
        System.out.println("Hasta pronto.");
    }

    private void mostrarEditoriales() throws SQLException {
        List<Editorial> editoriales = sistema.listarEditoriales();
        if (editoriales.isEmpty()) {
            System.out.println("No hay editoriales registradas.");
            return;
        }
        editoriales.forEach(System.out::println);
    }

    private void registrarEditorial() throws SQLException {
        String nombre = leerTexto("Nombre: ");
        String contacto = leerTexto("Contacto: ");
        double presupuesto = leerDouble("Presupuesto: ");
        Editorial editorial = sistema.registrarEditorial(nombre, contacto, presupuesto);
        System.out.println("Editorial registrada: " + editorial);
    }

    private void mostrarStands() throws SQLException {
        List<Stand> stands = sistema.listarStands();
        if (stands.isEmpty()) {
            System.out.println("No hay stands registrados.");
            return;
        }
        stands.forEach(System.out::println);
    }

    private void cambiarEstadoStand() throws SQLException {
        int id = leerEntero("ID del stand: ");
        System.out.println("Estados: DISPONIBLE, RESERVADO, OCUPADO, BLOQUEADO");
        EstadoStand estado = EstadoStand.valueOf(leerTexto("Nuevo estado: ").toUpperCase());
        sistema.cambiarEstadoStand(id, estado);
        System.out.println("Estado del stand actualizado.");
    }

    private void crearReserva() throws SQLException {
        int standId = leerEntero("ID del stand: ");
        int editorialId = leerEntero("ID de la editorial: ");
        String vencimiento = leerTexto("Fecha límite (AAAA-MM-DD): ");
        Reserva reserva = sistema.crearReserva(standId, editorialId, vencimiento);
        System.out.println("Reservación creada: " + reserva);
    }

    private void mostrarReservas() throws SQLException {
        List<Reserva> reservas = sistema.listarReservas();
        if (reservas.isEmpty()) {
            System.out.println("No hay reservaciones.");
            return;
        }
        reservas.forEach(System.out::println);
    }

    private void cerrarReserva() throws SQLException {
        int id = leerEntero("ID de la reservación: ");
        sistema.cerrarReserva(id);
        System.out.println("Reservación cerrada.");
    }

    private void registrarPago() throws SQLException {
        int reservaId = leerEntero("ID de la reservación: ");
        int editorialId = leerEntero("ID de la editorial: ");
        double monto = leerDouble("Monto del abono: ");
        String fecha = leerTexto("Fecha de pago (AAAA-MM-DD): ");
        String concepto = leerTexto("Concepto: ");
        Pago pago = sistema.registrarPago(reservaId, editorialId, monto, fecha, concepto);
        System.out.println("Pago registrado: " + pago);
    }

    private void mostrarPagosDelMes() throws SQLException {
        int mes = leerEntero("Mes (1-12): ");
        List<Pago> pagos = sistema.listarPagosPorMes(mes);
        if (pagos.isEmpty()) {
            System.out.println("No hay pagos en ese mes.");
            return;
        }
        pagos.forEach(System.out::println);
    }

    private void mostrarPagosDeReserva() throws SQLException {
        int reservaId = leerEntero("ID de la reservación: ");
        int editorialId = leerEntero("ID de la editorial: ");
        List<Pago> pagos = sistema.listarPagosDeReserva(reservaId, editorialId);
        pagos.forEach(System.out::println);
        System.out.printf("Total pagado: %.2f | Saldo restante: %.2f%n",
                sistema.totalPagado(pagos), sistema.obtenerSaldo(reservaId, editorialId));
    }

    private void mostrarMensajes() {
        List<Mensaje> mensajes = sistema.listarMensajes();
        if (mensajes.isEmpty()) {
            System.out.println("Aún no se han generado mensajes.");
            return;
        }
        mensajes.forEach(System.out::println);
    }

    private String leerTexto(String etiqueta) {
        System.out.print(etiqueta);
        return scanner.nextLine().trim();
    }

    private int leerEntero(String etiqueta) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(etiqueta));
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un número entero válido.");
            }
        }
    }

    private double leerDouble(String etiqueta) {
        while (true) {
            try {
                double valor = Double.parseDouble(leerTexto(etiqueta));
                if (Double.isFinite(valor)) {
                    return valor;
                }
            } catch (NumberFormatException ignored) {
                // Se solicita de nuevo una entrada numérica válida.
            }
            System.out.println("Ingresa un número válido.");
        }
    }
}
