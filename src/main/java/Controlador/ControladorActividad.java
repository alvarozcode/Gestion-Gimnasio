package Controlador;

import Modelo.Actividad;
import Modelo.ActividadDAO;
import Modelo.Monitor;
import Vista.VistaActividades;
import Vista.VistaNuevaActividad;
import Vista.VistaActualizarActividad;
import Vista.VistaPrincipal;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

public class ControladorActividad implements ActionListener {

    private final SessionFactory sessionFactory;
    private final VistaActividades vActividades;
    private final VistaPrincipal vPrincipal;
    private VistaNuevaActividad vNuevaActividad;
    private VistaActualizarActividad vActualizarActividad;
    private final ActividadDAO actividadDAO;

    // Constructor: Recibe todo lo necesario del Principal
    public ControladorActividad(SessionFactory sessionFactory, VistaPrincipal vPrincipal, VistaActividades vActividades) {
        this.sessionFactory = sessionFactory;
        this.vPrincipal = vPrincipal;
        this.vActividades = vActividades;
        this.actividadDAO = new ActividadDAO();
        
        //Inicializamos las ventanas emergentes propias de Actividad
        this.vNuevaActividad = new VistaNuevaActividad(vPrincipal, true);
        this.vActualizarActividad = new VistaActualizarActividad(vPrincipal, true);
        
        //Ponemos a escuchar los botones
        addListeners();
    }

    private void addListeners() {
        //Botones del panel principal de Actividades
        vActividades.jButtonNuevaActividad.addActionListener(this);
        vActividades.jButtonBajaActividad.addActionListener(this);
        vActividades.jButtonActualizarActividad.addActionListener(this);
        vActividades.jButtonBuscar.addActionListener(this);
        vActividades.jButtonMostrarTodos.addActionListener(this);
        vActividades.jButtonEstadisticas.addActionListener(this); 
        
        // Botones de la ventana "Nueva Actividad"
        vNuevaActividad.jButtonInsertar.addActionListener(this);
        vNuevaActividad.jButtonCancelar.addActionListener(this);
        
        // Botones de la ventana "Actualizar Actividad"
        vActualizarActividad.jButtonActualizar.addActionListener(this);
        vActualizarActividad.jButtonCancelar.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "NuevaActividad":
                abrirNuevaActividad();
                break;
            case "InsertarActividad":
                insertarActividadBD();
                break;
            case "CancelarActividad":
                vNuevaActividad.dispose();
                break;
            case "BajaActividad":
                bajaActividad();
                break;
            case "ActualizarActividad":
                abrirActualizarActividad();
                break;
            case "ConfirmarActualizarActividad":
                actualizarActividadBD();
                break;
            case "CancelarActualizarActividad":
                vActualizarActividad.dispose();
                break;
            case "BuscarActividad":
                realizarBusqueda();
                break;
            case "MostrarTodasActividades":
                vActividades.jTextFieldBuscar.setText("");
                cargarTablaActividades();
                break;
            case "EstadisticasActividad":
                mostrarEstadisticas();
                break;
        }
    }


    // Método público para que el Principal pueda pedir que se recargue la tabla
    public void cargarTablaActividades() {
        Session sesion = sessionFactory.openSession();
        try {
            List<Actividad> lista = actividadDAO.listaActividades(sesion);
            // Reutilizamos tu clase de gestión de tablas
            GestionTablasActividades.rellenarTablaActividades(vActividades.jTableActividades, lista);
        } catch (Exception ex) {
            System.out.println("Error cargando actividades: " + ex.getMessage());
        } finally {
            sesion.close();
        }
    }

    private void abrirNuevaActividad() {
        vNuevaActividad.jTextFieldNombre.setText("");
        vNuevaActividad.jTextAreaDescripcion.setText("");
        vNuevaActividad.jTextFieldPrecio.setText("");
        vNuevaActividad.jComboBoxDia.setSelectedIndex(0);
        vNuevaActividad.jComboBoxHora.setSelectedIndex(0);
        
        cargarComboMonitores(vNuevaActividad.jComboBoxMonitor);

        Session sesion = sessionFactory.openSession();
        try {
            String nuevoId = actividadDAO.obtenerNuevoIdActividad(sesion);
            vNuevaActividad.jTextFieldId.setText(nuevoId);
        } finally {
            sesion.close();
        }
        vNuevaActividad.setLocationRelativeTo(null);
        vNuevaActividad.setVisible(true);
    }

    private void insertarActividadBD() {
        String id = vNuevaActividad.jTextFieldId.getText();
        String nombre = vNuevaActividad.jTextFieldNombre.getText();
        String desc = vNuevaActividad.jTextAreaDescripcion.getText();
        String dia = (String) vNuevaActividad.jComboBoxDia.getSelectedItem();
        int hora = 0, precio = 0;
        
        // --- VALIDACIÓN 37.a (Campos vacíos) ---
        if (nombre.isEmpty() || desc.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(vNuevaActividad, "Nombre y descripción obligatorios.");
            return;
        }

        try {
            hora = Integer.parseInt(vNuevaActividad.jComboBoxHora.getSelectedItem().toString());
            precio = Integer.parseInt(vNuevaActividad.jTextFieldPrecio.getText());
            
            // --- VALIDACIÓN 37.b (Precio Positivo) ---
            if (precio < 0) {
                 javax.swing.JOptionPane.showMessageDialog(vNuevaActividad, "El precio no puede ser negativo.");
                 return;
            }
            
        } catch(Exception e) {
            javax.swing.JOptionPane.showMessageDialog(vNuevaActividad, "Error en hora o precio (deben ser números).");
            return;
        }

        String monitorSel = (String) vNuevaActividad.jComboBoxMonitor.getSelectedItem();
        if (monitorSel == null) return;
        String codMonitor = monitorSel.split(" - ")[0];

        Session sesion = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = sesion.beginTransaction();
            
            // --- VALIDACIÓN 37.c (Monitor Ocupado) ---
            if (actividadDAO.monitorOcupado(sesion, codMonitor, dia, hora)) {
                javax.swing.JOptionPane.showMessageDialog(vNuevaActividad, "El monitor ya tiene clase a esa hora.");
                return;
            }
            
            Monitor m = sesion.get(Monitor.class, codMonitor);
            // Usamos el constructor o setters según tu modelo
            Actividad a = new Actividad(); 
            a.setIdActividad(id);
            a.setNombre(nombre);
            a.setDescripcion(desc);
            a.setDia(dia);
            a.setHora(hora);
            a.setPrecioBaseMes(precio);
            a.setMonitorResponsable(m);

            actividadDAO.insertarActividad(sesion, a);
            tx.commit();
            
            vNuevaActividad.dispose();
            cargarTablaActividades();
            javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Actividad creada.");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            javax.swing.JOptionPane.showMessageDialog(vNuevaActividad, "Error: " + e.getMessage());
        } finally {
            sesion.close();
        }
    }

    private void bajaActividad() {
        int fila = vActividades.jTableActividades.getSelectedRow();
        if (fila == -1) {
            javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Selecciona una actividad.", "Aviso", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = vActividades.jTableActividades.getValueAt(fila, 0).toString();
        String nombre = vActividades.jTableActividades.getValueAt(fila, 1).toString();
        
        int opt = javax.swing.JOptionPane.showConfirmDialog(vPrincipal, "¿Eliminar actividad " + nombre + "?", "Confirmar", javax.swing.JOptionPane.YES_NO_OPTION);
        
        if (opt == javax.swing.JOptionPane.YES_OPTION) {
            Session sesion = sessionFactory.openSession();
            Transaction tx = null;
            try {
                tx = sesion.beginTransaction();
                actividadDAO.borrarActividad(sesion, id);
                tx.commit();
                cargarTablaActividades();
                javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Actividad eliminada.");
            } catch (Exception e) {
                if (tx != null) tx.rollback();
                javax.swing.JOptionPane.showMessageDialog(vPrincipal, "No se puede borrar (posibles socios inscritos).\nError: " + e.getMessage());
            } finally {
                sesion.close();
            }
        }
    }

    private void abrirActualizarActividad() {
        int fila = vActividades.jTableActividades.getSelectedRow();
        if (fila == -1) {
            javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Debes seleccionar una actividad.", "Error", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = vActividades.jTableActividades.getValueAt(fila, 0).toString();
        String nombre = vActividades.jTableActividades.getValueAt(fila, 1).toString();
        String dia = vActividades.jTableActividades.getValueAt(fila, 2).toString();
        String hora = vActividades.jTableActividades.getValueAt(fila, 3).toString();
        String desc = vActividades.jTableActividades.getValueAt(fila, 4).toString();
        String precio = vActividades.jTableActividades.getValueAt(fila, 5).toString();
        String nombreMonitorTabla = vActividades.jTableActividades.getValueAt(fila, 6).toString();

        vActualizarActividad.jTextFieldId.setText(id);
        vActualizarActividad.jTextFieldNombre.setText(nombre);
        vActualizarActividad.jTextAreaDescripcion.setText(desc);
        vActualizarActividad.jTextFieldPrecio.setText(precio);
        vActualizarActividad.jComboBoxDia.setSelectedItem(dia);
        vActualizarActividad.jComboBoxHora.setSelectedItem(hora);

        cargarComboMonitores(vActualizarActividad.jComboBoxMonitor);
        
        // Seleccionar el monitor correcto en el combo
        for (int i = 0; i < vActualizarActividad.jComboBoxMonitor.getItemCount(); i++) {
            String item = vActualizarActividad.jComboBoxMonitor.getItemAt(i);
            if (item.contains(nombreMonitorTabla)) {
                vActualizarActividad.jComboBoxMonitor.setSelectedIndex(i);
                break;
            }
        }
        vActualizarActividad.setLocationRelativeTo(null);
        vActualizarActividad.setVisible(true);
    }

    private void actualizarActividadBD() {
        String id = vActualizarActividad.jTextFieldId.getText();
        String nombre = vActualizarActividad.jTextFieldNombre.getText();
        String desc = vActualizarActividad.jTextAreaDescripcion.getText();
        String dia = (String) vActualizarActividad.jComboBoxDia.getSelectedItem();
        int hora = 0, precio = 0;
        
        // --- VALIDACIÓN 37.a (Campos vacíos) ---
        if (nombre.isEmpty() || desc.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(vActualizarActividad, "Nombre y descripción obligatorios.");
            return;
        }

        try {
             hora = Integer.parseInt(vActualizarActividad.jComboBoxHora.getSelectedItem().toString());
             precio = Integer.parseInt(vActualizarActividad.jTextFieldPrecio.getText());
             
             // --- VALIDACIÓN 37.b (Precio Positivo)---
             if (precio < 0) {
                 javax.swing.JOptionPane.showMessageDialog(vActualizarActividad, "El precio no puede ser negativo.");
                 return;
             }
             
        } catch(Exception e) {
             javax.swing.JOptionPane.showMessageDialog(vActualizarActividad, "Error en hora o precio.");
             return;
        }

        String monitorSel = (String) vActualizarActividad.jComboBoxMonitor.getSelectedItem();
        String codMonitor = monitorSel.split(" - ")[0];

        Session sesion = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = sesion.beginTransaction();
            
            // --- VALIDACIÓN 37.c (Monitor Ocupado al Actualizar) ---
            // Recuperamos la actividad antigua para ver si hemos cambiado el horario o el monitor
            Actividad old = sesion.get(Actividad.class, id);
            boolean mismoHorario = old.getDia().equals(dia) && old.getHora() == hora;
            boolean mismoMonitor = old.getMonitorResponsable().getCodMonitor().equals(codMonitor);
            

            if (!mismoHorario || !mismoMonitor) {
                if (actividadDAO.monitorOcupado(sesion, codMonitor, dia, hora)) {
                    javax.swing.JOptionPane.showMessageDialog(vActualizarActividad, "El monitor ya tiene clase a esa hora.");
                    return;
                }
            }
            
            Monitor m = sesion.get(Monitor.class, codMonitor);
            
            Actividad a = new Actividad();
            a.setIdActividad(id);
            a.setNombre(nombre);
            a.setDescripcion(desc);
            a.setDia(dia);
            a.setHora(hora);
            a.setPrecioBaseMes(precio);
            a.setMonitorResponsable(m);

            actividadDAO.actualizarActividad(sesion, a);
            tx.commit();
            
            vActualizarActividad.dispose();
            cargarTablaActividades();
            javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Actividad actualizada.");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            javax.swing.JOptionPane.showMessageDialog(vActualizarActividad, "Error: " + e.getMessage());
        } finally {
            sesion.close();
        }
    }

    private void realizarBusqueda() {
        String texto = vActividades.jTextFieldBuscar.getText();
        String criterio = (String) vActividades.jComboBoxCriterio.getSelectedItem();
        
        if (texto.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Escribe algo para buscar.");
            return;
        }

        Session sesion = sessionFactory.openSession();
        try {
            List<Actividad> resultados = actividadDAO.buscarActividades(sesion, criterio, texto);
            GestionTablasActividades.rellenarTablaActividades(vActividades.jTableActividades, resultados);
            if (resultados.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(vPrincipal, "No se encontraron resultados.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            sesion.close();
        }
    }

    private void mostrarEstadisticas() {
        int fila = vActividades.jTableActividades.getSelectedRow();
        if (fila == -1) {
             javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Selecciona una actividad primero.");
             return;
        }
        String id = vActividades.jTableActividades.getValueAt(fila, 0).toString();
        Session sesion = sessionFactory.openSession();
        try {
            //Se Lanza el procedimiento y muestra la ventana modal
            actividadDAO.obtenerEstadisticas(sesion, id);
        } catch (Exception ex) {
            System.out.println("Error stats: " + ex.getMessage());
            javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Error al obtener estadísticas: " + ex.getMessage());
        } finally {
            sesion.close();
        }
    }
    
    // Método auxiliar necesario para cargar el combo
    private void cargarComboMonitores(javax.swing.JComboBox<String> combo) {
        combo.removeAllItems();
        Session sesion = sessionFactory.openSession();
        try {
            List<Monitor> monitores = new Modelo.MonitorDAO().listaMonitores(sesion);
            for (Monitor m : monitores) {
                combo.addItem(m.getCodMonitor() + " - " + m.getNombre());
            }
        } finally {
            sesion.close();
        }
    }
    
}