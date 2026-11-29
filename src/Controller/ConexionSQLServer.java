package Controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexión para la instancia de SQL Server indicada por el usuario.
 * Por defecto usa autenticación de Windows y la instancia SQLEXPRESS.
 * Puede sobrescribirse mediante propiedades -Ddb.*.
 * Ejemplo SQL: -Ddb.server=localhost -Ddb.instance=SQLEXPRESS
 * Ejemplo autenticación SQL: -Ddb.user=usuario -Ddb.password=clave
 */
public final class ConexionSQLServer {
    private static final String SERVER = System.getProperty("db.server", "DESKTOP-3CC4J98");
    private static final String INSTANCE = System.getProperty("db.instance", "SQLEXPRESS");
    private static final String DATABASE = System.getProperty("db.name", "Mercadito_Municipal");
    private static final String USER = System.getProperty("db.user", "");
    private static final String PASSWORD = System.getProperty("db.password", "");

    private ConexionSQLServer() {}

    public static Connection conectar() throws SQLException {
        // Fuerza la carga del controlador y entrega un mensaje claro si falta el JAR.
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException(
                    "No se encontro el controlador JDBC de SQL Server. "
                    + "Agrega Mercado_Municipal/lib/mssql-jdbc.jar al proyecto "
                    + "en NetBeans y vuelve a ejecutarlo.", ex);
        }

        String url = "jdbc:sqlserver://" + SERVER
                + (INSTANCE.isBlank() ? "" : "\\" + INSTANCE)
                + ";databaseName=" + DATABASE
                + ";encrypt=true;trustServerCertificate=true;";
        if (!USER.isBlank()) {
            return DriverManager.getConnection(url, USER, PASSWORD);
        }
        return DriverManager.getConnection(url + "integratedSecurity=true;");
    }
}
