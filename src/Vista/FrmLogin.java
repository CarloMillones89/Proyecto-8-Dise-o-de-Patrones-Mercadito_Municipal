package Vista;

import DAO.AutenticacionDAO;
import Modelo.SesionUsuario;
import java.awt.*;
import javax.swing.*;

public class FrmLogin extends JFrame {
    private final JTextField usuario=new JTextField(22);
    private final JPasswordField clave=new JPasswordField(22);

    public FrmLogin(){
        setTitle("Mercadito Municipal | Iniciar sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(470,360); setLocationRelativeTo(null); setResizable(false);
        JPanel fondo=new JPanel(new GridBagLayout()); fondo.setBackground(new Color(244,248,245));
        JPanel card=new JPanel(new GridBagLayout()); card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220,230,222)),
                BorderFactory.createEmptyBorder(25,32,25,32)));
        GridBagConstraints g=new GridBagConstraints(); g.gridx=0;g.gridy=0;g.gridwidth=2;g.insets=new Insets(7,5,7,5);g.fill=GridBagConstraints.HORIZONTAL;
        JLabel titulo=new JLabel("MERCADITO MUNICIPAL",SwingConstants.CENTER); titulo.setFont(new Font("SansSerif",Font.BOLD,22)); titulo.setForeground(new Color(30,110,70)); card.add(titulo,g);
        g.gridy++; JLabel sub=new JLabel("Tu mercado, ahora en línea",SwingConstants.CENTER); sub.setForeground(Color.GRAY);card.add(sub,g);
        g.gridy++;g.gridwidth=1;card.add(new JLabel("Usuario"),g);g.gridx=1;card.add(usuario,g);
        g.gridx=0;g.gridy++;card.add(new JLabel("Contraseña"),g);g.gridx=1;card.add(clave,g);
        g.gridx=0;g.gridy++;g.gridwidth=2;
        JButton entrar=new JButton("Iniciar sesión"); entrar.setBackground(new Color(35,135,82));entrar.setForeground(Color.WHITE);entrar.setFocusPainted(false);card.add(entrar,g);
        g.gridy++; JLabel demo=new JLabel("<html><center>Demo cliente: cliente.demo / Cliente123!<br>Demo administrador: admin.demo / Admin123!</center></html>",SwingConstants.CENTER);demo.setFont(new Font("SansSerif",Font.PLAIN,11));demo.setForeground(Color.GRAY);card.add(demo,g);
        fondo.add(card);setContentPane(fondo);
        entrar.addActionListener(e->iniciarSesion()); clave.addActionListener(e->iniciarSesion());
    }
    private void iniciarSesion(){
        String u=usuario.getText().trim();String c=new String(clave.getPassword());
        if(u.isEmpty()||c.isEmpty()){JOptionPane.showMessageDialog(this,"Ingrese usuario y contraseña.");return;}
        try{
            SesionUsuario sesion=new AutenticacionDAO().autenticar(u,c);
            if(sesion==null){JOptionPane.showMessageDialog(this,"Credenciales incorrectas o usuario inactivo.");return;}
            new FrmPrincipalApp(sesion).setVisible(true);dispose();
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"No se pudo iniciar sesión:\\n"+ex.getMessage(),"Conexión",JOptionPane.ERROR_MESSAGE);}
    }
}
