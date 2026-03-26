package Controlador;

import Config.HibernateUtil;
import Vista.VistaConexion;
import Vista.VistaMensajesTexto;
import Vista.VistaPrincipal;
import org.hibernate.SessionFactory;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 *
 * @author alvar
 */
public class ControladorConexion implements ActionListener {

    private VistaConexion vConexion;
    private VistaMensajesTexto vMensaje;
    private VistaPrincipal vPrincipal;

    private String user;
    private String pass;

    public ControladorConexion() {

        //Inicializamos los objetos de las vistas
        vMensaje = new VistaMensajesTexto(); 
        vConexion = new VistaConexion(); 
        vPrincipal = new VistaPrincipal();

        addListeners(); 
        
        vConexion.pack(); 
        vConexion.setLocationRelativeTo(null); 
        vConexion.setResizable(false); 

        //Hacemos visible la ventana de login
        vConexion.setVisible(true); 

    }

    // Método para añadir listener
    public void addListeners() {
        vConexion.jButtonEntrarAplicacion.addActionListener(this);
        vConexion.jButtonSalirDialogoConexion.addActionListener(this);
        vPrincipal.jMenuItemSalir.addActionListener(this);
        vPrincipal.jMenuItemInicio.addActionListener(this);
        vPrincipal.jMenuItemMonitores.addActionListener(this);
        vPrincipal.jMenuItemSocios.addActionListener(this);
        vPrincipal.jMenuItemActividades.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) { 

        switch (e.getActionCommand()) { 

            case "EntrarAplicacion": 

                user = vConexion.jTextFieldUsuario.getText().trim(); 
                pass = new String(vConexion.jPasswordField.getPassword()); 

                SessionFactory sessionFactory;

                try {

                    sessionFactory = HibernateUtil.buildSessionFactory(user, pass); 

                    if (sessionFactory == null || sessionFactory.isClosed()) { 
                        vMensaje.Mensaje(null, "Error al introducir las credenciales", null, "error"); 
                        return;
                    }

                    // Si todo va bien...
                    vMensaje.Mensaje(null, "Conexión correcta con Hibernate\nVa a acceder a la aplicación", null, "info");

                    vConexion.dispose(); 

                    new ControladorPrincipal(sessionFactory); 

                } catch (Exception ex) {
                    HibernateUtil.close();
                    vMensaje.Mensaje(vConexion, "No se pudo conectar con la base de datos." + "\nDetalle: " + ex.getMessage(), null, "error"); 
                }
                break;

            case "SalirDialogoConexion":
                vMensaje.Mensaje(vConexion, "Salida correcta de la aplicación", null, "info"); 
                vConexion.dispose(); 
                System.exit(0); 
                break;
        }
    }
}
