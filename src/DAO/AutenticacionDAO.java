package DAO;

import Modelo.SesionUsuario;
import Singleton.DatabaseSingleton;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.util.Arrays;

public class AutenticacionDAO {
    public SesionUsuario autenticar(String usuario, String clave) throws SQLException {
        String sql = "SELECT TOP 1 id_usuario,nombre_completo,usuario,rol,dni,id_tienda,password_hash,password_salt "
                   + "FROM dbo.usuarios_app WHERE usuario=? AND activo=1";
        try (PreparedStatement ps=DatabaseSingleton.getInstancia().getConexion().prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) return null;
                byte[] salt=rs.getBytes("password_salt");
                byte[] esperado=rs.getBytes("password_hash");
                byte[] pass=clave.getBytes(StandardCharsets.UTF_8);
                byte[] combinado=new byte[salt.length+pass.length];
                System.arraycopy(salt,0,combinado,0,salt.length);
                System.arraycopy(pass,0,combinado,salt.length,pass.length);
                byte[] calculado;
                try { calculado=MessageDigest.getInstance("SHA-256").digest(combinado); }
                catch(Exception ex){ throw new SQLException("No se pudo validar la contraseña.",ex); }
                if (!MessageDigest.isEqual(esperado,calculado)) return null;
                int tienda=rs.getInt("id_tienda");
                Integer idTienda=rs.wasNull()?null:tienda;
                return new SesionUsuario(rs.getInt("id_usuario"),rs.getString("nombre_completo"),
                    rs.getString("usuario"),rs.getString("rol"),rs.getString("dni"),idTienda);
            }
        }
    }
}
