package Vista;

import Controller.CatalogoController;
import DAO.ProductoDAOProxy;
import DAO.CompraDAO;
import Modelo.*;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanelTiendaCliente extends JPanel {
    private final SesionUsuario sesion;
    private final CatalogoController carrito=new CatalogoController();
    private final ProductoDAOProxy proxy=new ProductoDAOProxy("CLIENTE");
    private final DefaultTableModel productosModel=modelo(new String[]{"ID","Código","Producto","Categoría","Precio (S/)","Stock"});
    private final DefaultTableModel carritoModel=modelo(new String[]{"ID","Producto","Precio","Cantidad","Subtotal"});
    private final JTable tablaProductos=new JTable(productosModel), tablaCarrito=new JTable(carritoModel);
    private final JTextField buscar=new JTextField(18);
    private final JLabel total=new JLabel("Total: S/ 0.00");

    public PanelTiendaCliente(SesionUsuario sesion){
        this.sesion=sesion;setLayout(new BorderLayout(12,12));setBorder(BorderFactory.createEmptyBorder(16,18,16,18));setBackground(new Color(247,249,247));
        JLabel titulo=new JLabel("Catálogo de productos");titulo.setFont(new Font("SansSerif",Font.BOLD,24));
        JPanel north=new JPanel(new BorderLayout(8,8));north.setOpaque(false);north.add(titulo,BorderLayout.NORTH);
        JPanel acciones=new JPanel(new FlowLayout(FlowLayout.LEFT));acciones.setOpaque(false);acciones.add(new JLabel("Buscar:"));acciones.add(buscar);
        JButton filtrar=new JButton("Buscar"),actualizar=new JButton("Actualizar"),agregar=new JButton("Agregar al carrito");
        acciones.add(filtrar);acciones.add(actualizar);acciones.add(agregar);north.add(acciones,BorderLayout.SOUTH);add(north,BorderLayout.NORTH);
        tablaProductos.setRowHeight(28);tablaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCarrito.setRowHeight(26);tablaCarrito.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel centro=new JPanel(new GridLayout(1,2,12,0));centro.setOpaque(false);
        centro.add(panelTabla("Productos disponibles",tablaProductos));centro.add(panelTabla("Mi carrito",tablaCarrito));add(centro,BorderLayout.CENTER);
        JPanel south=new JPanel(new FlowLayout(FlowLayout.RIGHT));south.setOpaque(false);total.setFont(new Font("SansSerif",Font.BOLD,18));JButton quitar=new JButton("Quitar seleccionado"),comprar=new JButton("Continuar con la compra");
        south.add(quitar);south.add(total);south.add(comprar);add(south,BorderLayout.SOUTH);
        filtrar.addActionListener(e->cargarProductos(buscar.getText().trim()));buscar.addActionListener(e->cargarProductos(buscar.getText().trim()));
        actualizar.addActionListener(e->cargarProductos(""));agregar.addActionListener(e->agregar());quitar.addActionListener(e->quitar());comprar.addActionListener(e->checkout());
        cargarProductos("");
    }
    private JPanel panelTabla(String titulo,JTable tabla){JPanel p=new JPanel(new BorderLayout(4,4));p.setBackground(Color.WHITE);JLabel l=new JLabel(titulo);l.setFont(new Font("SansSerif",Font.BOLD,16));p.add(l,BorderLayout.NORTH);p.add(new JScrollPane(tabla),BorderLayout.CENTER);return p;}
    private DefaultTableModel modelo(String[] cols){return new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};}
    private void cargarProductos(String filtro){
        productosModel.setRowCount(0);
        try{for(Producto x:proxy.consultarProductosDisponibles()){
            if(filtro.isEmpty()||x.getNombre().toLowerCase().contains(filtro.toLowerCase())||(x.getCodigoBarras()!=null&&x.getCodigoBarras().contains(filtro)))
                productosModel.addRow(new Object[]{x.getIdProducto(),x.getCodigoBarras(),x.getNombre(),x.getCategoria(),String.format(Locale.US,"%.2f",x.getPrecioVenta()),x.getStockActual()});
        }}catch(Exception ex){mensaje("No se pudo cargar el catálogo: "+ex.getMessage());}
    }
    private void agregar(){
        int row=tablaProductos.getSelectedRow();if(row<0){mensaje("Seleccione un producto.");return;}
        try{
            // Los valores de una JTable/JOptionPane pueden venir como String u otro Number.
            // No se deben convertir mediante casting directo a Integer.
            int id = Integer.parseInt(String.valueOf(productosModel.getValueAt(row, 0)).trim());
            int stock = Integer.parseInt(String.valueOf(productosModel.getValueAt(row, 5)).trim());

            Object respuesta = JOptionPane.showInputDialog(
                    this,
                    "Cantidad a agregar:",
                    "Agregar al carrito",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    null,
                    "1"
            );
            if (respuesta == null) return; // El usuario canceló.

            int cant;
            try {
                cant = Integer.parseInt(respuesta.toString().trim());
            } catch (NumberFormatException ex) {
                mensaje("Ingrese una cantidad entera válida.");
                return;
            }

            if (cant < 1 || cant > stock) {
                mensaje("Cantidad no válida para el stock disponible.");
                return;
            }
            Producto prod=null;for(Producto x:proxy.consultarProductosDisponibles())if(x.getIdProducto()==id){prod=x;break;}
            if(prod==null)return;
            boolean existe=false;
            for(DetalleCarrito d:carrito.obtenerProductosCarrito())if(d.getProducto().getIdProducto()==id){d.setCantidad(d.getCantidad()+cant);existe=true;break;}
            if(!existe)carrito.agregarAlCarrito(prod,cant);
            refrescarCarrito();
        }catch(NullPointerException ignored){}catch(Exception ex){mensaje(ex.getMessage());}
    }
    private void quitar(){int row=tablaCarrito.getSelectedRow();if(row<0){mensaje("Seleccione un producto del carrito.");return;}carrito.eliminarDelCarrito((int)carritoModel.getValueAt(row,0));refrescarCarrito();}
    private void refrescarCarrito(){carritoModel.setRowCount(0);for(DetalleCarrito d:carrito.obtenerProductosCarrito())carritoModel.addRow(new Object[]{d.getProducto().getIdProducto(),d.getProducto().getNombre(),String.format(Locale.US,"%.2f",d.getProducto().getPrecioVenta()),d.getCantidad(),String.format(Locale.US,"%.2f",d.calcularSubtotal())});total.setText(String.format(Locale.US,"Total: S/ %.2f",carrito.obtenerTotal()));}
    private void checkout(){
        if(carrito.carritoEstaVacio()){mensaje("El carrito está vacío.");return;}
        JTextField dni=new JTextField(sesion.getDni()==null?"":sesion.getDni());
        JComboBox<String> tipo=new JComboBox<>(new String[]{"RECOJO EN TIENDA","DELIVERY"});
        JTextField direccion=new JTextField();
        JTextField envio=new JTextField("0.00");
        // El costo de envío es fijo: S/ 5.00 para delivery y S/ 0.00 para recojo.
        envio.setEditable(false);
        envio.setFocusable(false);
        direccion.setEnabled(false);
        tipo.addActionListener(e -> {
            boolean esDelivery = tipo.getSelectedIndex() == 1;
            direccion.setEnabled(esDelivery);
            envio.setText(esDelivery ? "5.00" : "0.00");
            if (!esDelivery) direccion.setText("");
        });
        JComboBox<String> pago=new JComboBox<>(new String[]{"EFECTIVO","YAPE","TARJETA"});
        Object[] campos={"DNI (8 dígitos):",dni,"Modalidad:",tipo,"Dirección (solo delivery):",direccion,"Costo de delivery (S/):",envio,"Medio de pago:",pago};
        int op=JOptionPane.showConfirmDialog(this,campos,"Finalizar compra",JOptionPane.OK_CANCEL_OPTION);
        if(op!=JOptionPane.OK_OPTION)return;
        String dniValue=dni.getText().trim();if(!dniValue.matches("\\d{8}")){mensaje("El DNI debe tener 8 dígitos.");return;}
        boolean delivery=tipo.getSelectedIndex()==1;double costo=0;
        try{
            // Se fija desde el programa; no se toma un importe editable del usuario.
            costo = delivery ? 5.00 : 0.00;
            if(delivery && direccion.getText().trim().isEmpty())
                throw new IllegalArgumentException("Ingrese la dirección de delivery.");
            SesionUsuario comprador=new SesionUsuario(sesion.getIdUsuario(),sesion.getNombre(),sesion.getUsuario(),sesion.getRol(),dniValue,sesion.getIdTienda());
            String metodo=(String)pago.getSelectedItem();String estado="EFECTIVO".equals(metodo)?"PENDIENTE":"APROBADO";
            int id=new CompraDAO().registrarCompra(comprador,carrito.obtenerProductosCarrito(),delivery?"DELIVERY":"TIENDA",delivery?direccion.getText().trim():null,costo,metodo,estado);
            carrito.vaciarCarrito();refrescarCarrito();cargarProductos("");
            mensaje("¡Pedido registrado!\\nNúmero de pedido: "+id+"\\nPago: "+estado+"\\nEl administrador ya puede gestionarlo.");
        }catch(Exception ex){mensaje("No se pudo completar la compra: "+ex.getMessage());}
    }
    private void mensaje(String s){JOptionPane.showMessageDialog(this,s,"Mercadito Municipal",JOptionPane.INFORMATION_MESSAGE);}
}
