package persistencia;

import modelo.Pago;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PagoDAO {
    public List<Pago> listarPorMes(Connection conexion, int mes) throws SQLException {
        String sql = "SELECT id, reserva_id, editorial_id, monto_abono, fecha_pago, mes_pago, concepto "
                + "FROM pagos WHERE mes_pago = ? ORDER BY fecha_pago, id";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, mes);
            return consultar(sentencia);
        }
    }

    public List<Pago> listarPorReservaYEditorial(Connection conexion, int reservaId, int editorialId)
            throws SQLException {
        String sql = "SELECT id, reserva_id, editorial_id, monto_abono, fecha_pago, mes_pago, concepto "
                + "FROM pagos WHERE reserva_id = ? AND editorial_id = ? ORDER BY fecha_pago, id";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, reservaId);
            sentencia.setInt(2, editorialId);
            return consultar(sentencia);
        }
    }

    public int siguienteId(Connection conexion) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 FROM pagos");
             ResultSet rs = sentencia.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public void insertar(Connection conexion, Pago pago) throws SQLException {
        String sql = "INSERT INTO pagos (id, reserva_id, editorial_id, monto_abono, fecha_pago, mes_pago, concepto) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, pago.getId());
            sentencia.setInt(2, pago.getReservaId());
            sentencia.setInt(3, pago.getEditorialId());
            sentencia.setDouble(4, pago.getMontoAbono());
            sentencia.setString(5, pago.getFechaPago());
            sentencia.setInt(6, pago.getMesPago());
            sentencia.setString(7, pago.getConcepto());
            sentencia.executeUpdate();
        }
    }

    private List<Pago> consultar(PreparedStatement sentencia) throws SQLException {
        List<Pago> pagos = new ArrayList<>();
        try (ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                pagos.add(new Pago(rs.getInt("id"), rs.getInt("reserva_id"), rs.getInt("editorial_id"),
                        rs.getDouble("monto_abono"), rs.getString("fecha_pago"), rs.getInt("mes_pago"),
                        rs.getString("concepto")));
            }
        }
        return pagos;
    }
}
