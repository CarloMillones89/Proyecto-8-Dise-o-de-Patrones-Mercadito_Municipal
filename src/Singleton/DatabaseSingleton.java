package Singleton;

import Controller.ConexionSQLServer;
import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseSingleton {
    private static DatabaseSingleton instancia;
    private Connection conexion;

    private DatabaseSingleton() {
        abrirConexion();
    }

    private void abrirConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                conexion = ConexionSQLServer.conectar();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo conectar con SQL Server: " + e.getMessage(), e);
        }
    }

    public static synchronized DatabaseSingleton getInstancia() {
        if (instancia == null) instancia = new DatabaseSingleton();
        return instancia;
    }

    public synchronized Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) abrirConexion();
            return conexion;
        } catch (SQLException e) {
            throw new IllegalStateException("Conexión SQL Server no disponible.", e);
        }
    }
}
