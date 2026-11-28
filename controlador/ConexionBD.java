package controlador;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:postgresql://ep-patient-lab-beayj9a1-pooler.c-9.us-east-2.aws.neon.tech:5432/PD6?sslmode=require";
    private static final String USUARIO = "PD6_owner";
    private static final String CONTRASENA = "npg_xgeS3p9cWILJ";

    public Connection obtenerConexion() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC de PostgreSQL en Referenced Libraries.", e);
        }
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    public void verificarConexion() throws SQLException {
        try (Connection conexion = obtenerConexion()) {
            if (!conexion.isValid(5)) {
                throw new SQLException("El servidor de base de datos no respondió a la verificación.");
            }
        }
    }
}