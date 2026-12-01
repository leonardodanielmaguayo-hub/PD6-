package persistencia;

import modelo.EstadoStand;
import modelo.Stand;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StandDAO {
    public List<Stand> listar(Connection conexion) throws SQLException {
        String sql = "SELECT id, codigo, ubicacion, precio, area, estado FROM stands ORDER BY id";
        List<Stand> resultado = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                resultado.add(mapear(rs));
            }
        }
        return resultado;
    }

    public Stand buscarPorId(Connection conexion, int id) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT id, codigo, ubicacion, precio, area, estado FROM stands WHERE id = ?")) {
            sentencia.setInt(1, id);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int siguienteId(Connection conexion) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 FROM stands");
             ResultSet rs = sentencia.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public void insertar(Connection conexion, Stand stand) throws SQLException {
        String sql = "INSERT INTO stands (id, codigo, ubicacion, precio, area, estado) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, stand.getId());
            sentencia.setString(2, stand.getCodigo());
            sentencia.setString(3, stand.getUbicacion());
            sentencia.setDouble(4, stand.getPrecio());
            sentencia.setDouble(5, stand.getArea());
            sentencia.setString(6, stand.getEstado().name());
            sentencia.executeUpdate();
        }
    }

    public void actualizarEstado(Connection conexion, int id, EstadoStand estado) throws SQLException {
        try (PreparedStatement sentencia =
                     conexion.prepareStatement("UPDATE stands SET estado = ? WHERE id = ?")) {
            sentencia.setString(1, estado.name());
            sentencia.setInt(2, id);
            if (sentencia.executeUpdate() != 1) {
                throw new SQLException("No se encontró el stand " + id + ".");
            }
        }
    }

    private Stand mapear(ResultSet rs) throws SQLException {
        return new Stand(rs.getInt("id"), rs.getString("codigo"), rs.getString("ubicacion"),
                rs.getDouble("precio"), rs.getDouble("area"),
                EstadoStand.valueOf(rs.getString("estado").toUpperCase()));
    }
}
