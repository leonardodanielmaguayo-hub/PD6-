package persistencia;

import modelo.Reserva;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {
    public List<Reserva> listar(Connection conexion) throws SQLException {
        String sql = "SELECT id, stand_id, editorial_id, fecha_reserva, fecha_vencimiento, "
                + "costo_total, saldo_pendiente, estado_reserva FROM reservas ORDER BY id";
        List<Reserva> resultado = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                resultado.add(mapear(rs));
            }
        }
        return resultado;
    }

    public Reserva buscarPorId(Connection conexion, int id) throws SQLException {
        String sql = "SELECT id, stand_id, editorial_id, fecha_reserva, fecha_vencimiento, "
                + "costo_total, saldo_pendiente, estado_reserva FROM reservas WHERE id = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int siguienteId(Connection conexion) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 FROM reservas");
             ResultSet rs = sentencia.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public void insertar(Connection conexion, Reserva reserva) throws SQLException {
        String sql = "INSERT INTO reservas (id, stand_id, editorial_id, fecha_reserva, fecha_vencimiento, "
                + "costo_total, saldo_pendiente, estado_reserva) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, reserva.getId());
            sentencia.setInt(2, reserva.getStandId());
            sentencia.setInt(3, reserva.getEditorialId());
            sentencia.setString(4, reserva.getFechaReserva());
            sentencia.setString(5, reserva.getFechaVencimiento());
            sentencia.setDouble(6, reserva.getCostoTotal());
            sentencia.setDouble(7, reserva.getSaldoPendiente());
            sentencia.setString(8, reserva.getEstadoReserva());
            sentencia.executeUpdate();
        }
    }

    public void actualizar(Connection conexion, Reserva reserva) throws SQLException {
        String sql = "UPDATE reservas SET saldo_pendiente = ?, estado_reserva = ? WHERE id = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setDouble(1, reserva.getSaldoPendiente());
            sentencia.setString(2, reserva.getEstadoReserva());
            sentencia.setInt(3, reserva.getId());
            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("No se encontró la reservación " + reserva.getId() + ".");
            }
        }
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
        return new Reserva(rs.getInt("id"), rs.getInt("stand_id"), rs.getInt("editorial_id"),
                rs.getString("fecha_reserva"), rs.getString("fecha_vencimiento"),
                rs.getDouble("costo_total"), rs.getDouble("saldo_pendiente"),
                rs.getString("estado_reserva"));
    }
}
