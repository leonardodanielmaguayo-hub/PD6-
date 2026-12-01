package persistencia;

import modelo.Editorial;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EditorialDAO {
    public List<Editorial> listar(Connection conexion) throws SQLException {
        String sql = "SELECT id, nombre, contacto, presupuesto FROM editoriales ORDER BY id";
        List<Editorial> resultado = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                resultado.add(new Editorial(rs.getInt("id"), rs.getString("nombre"),
                        rs.getString("contacto"), rs.getDouble("presupuesto")));
            }
        }
        return resultado;
    }

    public Editorial buscarPorId(Connection conexion, int id) throws SQLException {
        String sql = "SELECT id, nombre, contacto, presupuesto FROM editoriales WHERE id = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet rs = sentencia.executeQuery()) {
                if (rs.next()) {
                    return new Editorial(rs.getInt("id"), rs.getString("nombre"),
                            rs.getString("contacto"), rs.getDouble("presupuesto"));
                }
            }
        }
        return null;
    }

    public boolean existeNombre(Connection conexion, String nombre) throws SQLException {
        try (PreparedStatement sentencia =
                     conexion.prepareStatement("SELECT 1 FROM editoriales WHERE LOWER(nombre) = LOWER(?)")) {
            sentencia.setString(1, nombre);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int siguienteId(Connection conexion) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 FROM editoriales");
             ResultSet rs = sentencia.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public void insertar(Connection conexion, Editorial editorial) throws SQLException {
        String sql = "INSERT INTO editoriales (id, nombre, contacto, presupuesto) VALUES (?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, editorial.getId());
            sentencia.setString(2, editorial.getNombre());
            sentencia.setString(3, editorial.getContacto());
            sentencia.setDouble(4, editorial.getPresupuesto());
            sentencia.executeUpdate();
        }
    }
}
