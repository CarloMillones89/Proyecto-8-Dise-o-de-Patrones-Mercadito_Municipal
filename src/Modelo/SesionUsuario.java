package Modelo;

public class SesionUsuario {
    private final int idUsuario;
    private final String nombre;
    private final String usuario;
    private final String rol;
    private final String dni;
    private final Integer idTienda;

    public SesionUsuario(int idUsuario, String nombre, String usuario, String rol, String dni, Integer idTienda) {
        this.idUsuario=idUsuario; this.nombre=nombre; this.usuario=usuario; this.rol=rol; this.dni=dni; this.idTienda=idTienda;
    }
    public int getIdUsuario(){return idUsuario;}
    public String getNombre(){return nombre;}
    public String getUsuario(){return usuario;}
    public String getRol(){return rol;}
    public String getDni(){return dni;}
    public Integer getIdTienda(){return idTienda;}
}
