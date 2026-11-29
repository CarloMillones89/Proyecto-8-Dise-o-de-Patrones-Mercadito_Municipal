package Vista;

import Modelo.SesionUsuario;
import java.awt.*;
import javax.swing.*;

public class FrmPrincipalApp extends JFrame {
    private final SesionUsuario sesion;
    private final CardLayout cards=new CardLayout();
    private final JPanel contenido=new JPanel(cards);

    public FrmPrincipalApp(SesionUsuario sesion){
        this.sesion=sesion;
        setTitle("Mercadito Municipal | "+sesion.getRol());
        setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1120,720);setMinimumSize(new Dimension(900,600));setLocationRelativeTo(null);
        JPanel root=new JPanel(new BorderLayout());root.setBackground(Color.WHITE);
        JPanel top=new JPanel(new BorderLayout());top.setBackground(new Color(31,105,68));top.setBorder(BorderFactory.createEmptyBorder(12,18,12,18));
        JLabel marca=new JLabel("MERCADITO MUNICIPAL");marca.setForeground(Color.WHITE);marca.setFont(new Font("SansSerif",Font.BOLD,20));
        JLabel usuario=new JLabel(sesion.getNombre()+"  |  "+sesion.getRol());usuario.setForeground(Color.WHITE);
        JButton salir=new JButton("Cerrar sesión");salir.addActionListener(e->{new FrmLogin().setVisible(true);dispose();});
        top.add(marca,BorderLayout.WEST);JPanel right=new JPanel(new FlowLayout(FlowLayout.RIGHT,12,0));right.setOpaque(false);right.add(usuario);right.add(salir);top.add(right,BorderLayout.EAST);
        root.add(top,BorderLayout.NORTH);
        if("CLIENTE".equalsIgnoreCase(sesion.getRol())){
            PanelTiendaCliente tienda=new PanelTiendaCliente(sesion);
            contenido.add(tienda,"CLIENTE");cards.show(contenido,"CLIENTE");
        }else{
            JTabbedPane modulos = new JTabbedPane();
            modulos.addTab("Pedidos", new PanelAdminPedidos());
            modulos.addTab("Inventario", new PanelStock());
            modulos.addTab("Reportes", new PanelReportes());
            contenido.add(modulos,"ADMIN");cards.show(contenido,"ADMIN");
        }
        root.add(contenido,BorderLayout.CENTER);setContentPane(root);
    }
}
