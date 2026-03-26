package Controlador;

import Modelo.Actividad;
import Modelo.ActividadDAO;
import Modelo.Socio;
import Modelo.SocioDAO;
import Vista.VistaInscripciones;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Set;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Controlador auxiliar encargado de gestionar la ventana de Inscripciones.
 * Permite dar de alta y baja a socios en actividades (Relación N:M).
 */
public class ControladorUtilidades implements ActionListener {

    private final SessionFactory sessionFactory;
    private final VistaInscripciones vInscripciones;
    
    // Modelos visuales para las listas (JList)
    private DefaultListModel<Actividad> modeloInscritas;
    private DefaultListModel<Actividad> modeloDisponibles;

    public ControladorUtilidades(SessionFactory sessionFactory, VistaInscripciones vInscripciones) {
        this.sessionFactory = sessionFactory;
        this.vInscripciones = vInscripciones;
        
        // 1. Inicializamos los modelos de datos
        modeloInscritas = new DefaultListModel<>();
        modeloDisponibles = new DefaultListModel<>();
        
        // 2. Conectamos modelos a la vista
        this.vInscripciones.jListInscritas.setModel(modeloInscritas);
        this.vInscripciones.jListDisponibles.setModel(modeloDisponibles);
        
        addListeners();
        cargarSocios(); 
    }

    private void addListeners() {
        vInscripciones.jButtonAlta.addActionListener(this);
        vInscripciones.jButtonBaja.addActionListener(this);
        vInscripciones.jButtonCerrar.addActionListener(this);
        
        // Listener para recargar listas al cambiar de socio
        vInscripciones.jComboBoxSocios.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarListas(); 
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "AltaActividad":
                moverActividad(true); 
                break;
            case "BajaActividad":
                moverActividad(false); 
                break;
            case "CerrarInscripciones":
                vInscripciones.dispose();
                break;
        }
    }

    // --- CARGA DE DATOS ---
    private void cargarSocios() {
        vInscripciones.jComboBoxSocios.removeAllItems();
        Session sesion = sessionFactory.openSession();
        try {
            List<Socio> socios = new SocioDAO().listaSocios(sesion);
            for (Socio s : socios) {
                vInscripciones.jComboBoxSocios.addItem(s); 
            }
        } catch (Exception ex) {
            System.out.println("Error al cargar socios: " + ex.getMessage());
        } finally {
            sesion.close();
        }
    }

    private void cargarListas() {
        modeloInscritas.clear();
        modeloDisponibles.clear();
        
        Socio socioSeleccionado = (Socio) vInscripciones.jComboBoxSocios.getSelectedItem();
        if (socioSeleccionado == null) return;

        Session sesion = sessionFactory.openSession();
        try {
            //Usamos JOIN FETCH para traer las actividades y evitar LazyException
            Socio socioCompleto = new SocioDAO().obtenerSocioConActividades(sesion, socioSeleccionado.getNumeroSocio());
            Set<Actividad> misActividades = socioCompleto.getActividades();
            List<Actividad> todasLasActividades = new ActividadDAO().listaActividades(sesion);
            
            for (Actividad a : todasLasActividades) {
                if (contieneActividad(misActividades, a)) {
                    modeloInscritas.addElement(a);
                } else {
                    modeloDisponibles.addElement(a);
                }
            }
        } catch (Exception ex) {
            System.out.println("Error al cargar listas: " + ex.getMessage());
        } finally {
            sesion.close();
        }
    }
    
    private boolean contieneActividad(Set<Actividad> set, Actividad a) {
        for (Actividad act : set) {
            if (act.getIdActividad().equals(a.getIdActividad())) {
                return true;
            }
        }
        return false;
    }

    // --- LÓGICA DE MOVIMIENTO (ALTA/BAJA)---
    private void moverActividad(boolean esAlta) {
        Actividad actividadSeleccionada;
        
        if (esAlta) {
            actividadSeleccionada = vInscripciones.jListDisponibles.getSelectedValue();
        } else {
            actividadSeleccionada = vInscripciones.jListInscritas.getSelectedValue();
        }

        if (actividadSeleccionada == null) {
            JOptionPane.showMessageDialog(vInscripciones, "Selecciona una actividad primero.");
            return;
        }

        Socio socioSeleccionado = (Socio) vInscripciones.jComboBoxSocios.getSelectedItem();

        Session sesion = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = sesion.beginTransaction();
            
            // Re-asociamos los objetos a la sesión actual
            Socio s = (Socio) sesion.merge(socioSeleccionado);
            Actividad a = (Actividad) sesion.merge(actividadSeleccionada);
            
            SocioDAO dao = new SocioDAO();
            
            if (esAlta) {
                dao.inscribirSocio(sesion, s, a);
            } else {
                dao.desinscribirSocio(sesion, s, a);
            }
            
            tx.commit();
            cargarListas(); 
            
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            JOptionPane.showMessageDialog(vInscripciones, "Error al guardar: " + e.getMessage());
        } finally {
            sesion.close();
        }
    }
}