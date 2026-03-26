package Controlador;

import org.hibernate.SessionFactory;
import Vista.*;
import java.awt.CardLayout;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JOptionPane;

public class ControladorPrincipal implements ActionListener {

    private final SessionFactory sessionFactory;
    
    // Vistas principales
    private VistaPrincipal vPrincipal;
    private VistaInicio vInicio;
    private VistaMonitores vMonitores;
    private VistaSocios vSocios;
    private VistaActividades vActividades;
    
    // Sub-Controladores
    private ControladorActividad cActividad;
    private ControladorMonitor cMonitor;
    private ControladorSocio cSocio; 
    
    public ControladorPrincipal(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        
        // 1.Inicializar Vistas
        vPrincipal = new VistaPrincipal();
        vInicio = new VistaInicio();
        vMonitores = new VistaMonitores();
        vSocios = new VistaSocios();
        vActividades = new VistaActividades();
        
        // 2.Inicializar Sub-Controladores
        cActividad = new ControladorActividad(sessionFactory, vPrincipal, vActividades);
        cMonitor = new ControladorMonitor(sessionFactory, vPrincipal, vMonitores);
        cSocio = new ControladorSocio(sessionFactory, vPrincipal, vSocios);

        //3. Configurar Layout
        vPrincipal.getContentPane().setLayout(new CardLayout());
        vPrincipal.add(vInicio, "CardInicio");
        vPrincipal.add(vMonitores, "CardMonitores");
        vPrincipal.add(vSocios, "CardSocios");
        vPrincipal.add(vActividades, "CardActividades");

        // 4. Listeners del Menú
        addListeners();

        // 5. Mostrar Ventana
        vPrincipal.setTitle("Gestión del Gimnasio LA FORJA");
        vPrincipal.setExtendedState(java.awt.Frame.MAXIMIZED_BOTH);
        vPrincipal.setLocationRelativeTo(null);
        vPrincipal.setVisible(true);
    }

    private void addListeners() {
        vPrincipal.jMenuItemSalir.addActionListener(this);
        vPrincipal.jMenuItemInicio.addActionListener(this);
        vPrincipal.jMenuItemMonitores.addActionListener(this);
        vPrincipal.jMenuItemSocios.addActionListener(this);
        vPrincipal.jMenuItemActividades.addActionListener(this);
        vPrincipal.jMenuItemInscripciones.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        CardLayout cl = (CardLayout) (vPrincipal.getContentPane().getLayout());
        
        // Un switch limpio: Una línea por caso
        switch (e.getActionCommand()) {
            case "Salir":             salirAplicacion(); break;
            case "MenuInicio":        cl.show(vPrincipal.getContentPane(), "CardInicio"); break;
            case "MenuMonitores":     mostrarMonitores(cl); break;
            case "MenuSocios":        mostrarSocios(cl); break;
            case "MenuActividades":   mostrarActividades(cl); break;
            case "Inscripciones":     abrirInscripciones(); break;
        }
    }

    // --- MÉTODOS PRIVADOS ---

    private void mostrarMonitores(CardLayout cl) {
        cMonitor.cargarTablaMonitores();
        cl.show(vPrincipal.getContentPane(), "CardMonitores");
    }

    private void mostrarSocios(CardLayout cl) {
        cSocio.cargarTablaSocios();
        cl.show(vPrincipal.getContentPane(), "CardSocios");
    }

    private void mostrarActividades(CardLayout cl) {
        cActividad.cargarTablaActividades();
        cl.show(vPrincipal.getContentPane(), "CardActividades");
    }

    private void abrirInscripciones() {
        VistaInscripciones vInscripciones = new VistaInscripciones(vPrincipal, true);
        
        vInscripciones.setTitle("Gestión de Inscripciones");
        
        new ControladorUtilidades(sessionFactory, vInscripciones);
        vInscripciones.setLocationRelativeTo(null);
        vInscripciones.setVisible(true);
    }

    private void salirAplicacion() {
        JOptionPane.showMessageDialog(vPrincipal, "Cerrando la aplicación, ¡vuelve pronto al templo de los hierros!");
        vPrincipal.dispose();
        System.exit(0);
    }
}