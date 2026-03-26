package Controlador;

import Modelo.Monitor;
import Modelo.MonitorDAO;
import Vista.VistaActualizarMonitor;
import Vista.VistaMonitores;
import Vista.VistaNuevoMonitor;
import Vista.VistaPrincipal;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

public class ControladorMonitor implements ActionListener {

    private final SessionFactory sessionFactory;
    private final VistaPrincipal vPrincipal;
    private final VistaMonitores vMonitores;

    private VistaNuevoMonitor vNuevoMonitor;
    private VistaActualizarMonitor vActualizarMonitor;

    private final MonitorDAO monitorDAO;

    public ControladorMonitor(SessionFactory sessionFactory, VistaPrincipal vPrincipal, VistaMonitores vMonitores) {
        this.sessionFactory = sessionFactory;
        this.vPrincipal = vPrincipal;
        this.vMonitores = vMonitores;
        this.monitorDAO = new MonitorDAO();

        //Inicializamos las ventanas emergentes
        this.vNuevoMonitor = new VistaNuevoMonitor(vPrincipal, true);
        this.vActualizarMonitor = new VistaActualizarMonitor(vPrincipal, true);

        addListeners();
    }

    private void addListeners() {

        vMonitores.jButtonNuevoMonitor.addActionListener(this);
        vMonitores.jButtonBajaMonitor.addActionListener(this);
        vMonitores.jButtonActualizarMonitor.addActionListener(this);

        vNuevoMonitor.jButtonInsertar.addActionListener(this);
        vNuevoMonitor.jButtonCancelar.addActionListener(this);

        vActualizarMonitor.jButtonActualizar.addActionListener(this);
        vActualizarMonitor.jButtonCancelar.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "NuevoMonitor":
                abrirNuevoMonitor();
                break;
            case "InsertarMonitor":
                insertarMonitorBD();
                break;
            case "CancelarMonitor":
                vNuevoMonitor.dispose();
                break;
            case "BajaMonitor":
                bajaMonitor();
                break;
            case "ActualizarMonitor":
                abrirActualizarMonitor();
                break;
            case "ConfirmarActualizar":
                actualizarMonitorBD();
                break;
            case "CancelarActualizar":
                vActualizarMonitor.dispose();
                break;
        }
    }

    // --- MÉTODOS LÓGICOS (Traídos desde el Principal) ---
    public void cargarTablaMonitores() {
        GestionTablasMonitor.inicializarTablaMonitores(vMonitores);
        GestionTablasMonitor.dibujarTablaMonitores(vMonitores);
        Session sesion = sessionFactory.openSession();
        try {
            List<Monitor> lista = monitorDAO.listaMonitores(sesion);
            GestionTablasMonitor.vaciarTablaMonitores();
            GestionTablasMonitor.rellenarTablaMonitores(lista);
        } catch (Exception e) {
            System.out.println("Error al cargar monitores: " + e.getMessage());
        } finally {
            sesion.close();
        }
    }

    private void abrirNuevoMonitor() {
        vNuevoMonitor.jTextFieldNombre.setText("");
        vNuevoMonitor.jTextFieldDNI.setText("");
        vNuevoMonitor.jTextFieldTelefono.setText("");
        vNuevoMonitor.jTextFieldCorreo.setText("");
        vNuevoMonitor.jTextFieldNick.setText("");
        vNuevoMonitor.jDateFecha.setDate(null);

        Session sesion = sessionFactory.openSession();
        try {
            String nuevoCodigo = monitorDAO.obtenerNuevoCodigo(sesion);
            vNuevoMonitor.jTextFieldCodigo.setText(nuevoCodigo);
        } catch (Exception e) {
            System.out.println("Error al calcular código: " + e.getMessage());
        } finally {
            sesion.close();
        }
        vNuevoMonitor.setLocationRelativeTo(null);
        vNuevoMonitor.setVisible(true);
    }

    private void insertarMonitorBD() {
        String cod = vNuevoMonitor.jTextFieldCodigo.getText();
        String nom = vNuevoMonitor.jTextFieldNombre.getText();
        String dni = vNuevoMonitor.jTextFieldDNI.getText();
        String tlf = vNuevoMonitor.jTextFieldTelefono.getText();
        String correo = vNuevoMonitor.jTextFieldCorreo.getText();
        String nick = vNuevoMonitor.jTextFieldNick.getText();

        String fecha = "";
        if (vNuevoMonitor.jDateFecha.getDate() != null) {
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
            fecha = formato.format(vNuevoMonitor.jDateFecha.getDate());
        }

        //---- 1. VALIDACIÓN de que todos los campos son correctos -----
        if (nom.isEmpty() || dni.isEmpty() || tlf.isEmpty() || correo.isEmpty() || nick.isEmpty()) {

            // Muestra el mensaje de error en ventana modal
            javax.swing.JOptionPane.showMessageDialog(null,
                    "Todos los campos son obligatorios.\nPor favor, rellene el formulario completo.",
                    "Error de Datos",
                    javax.swing.JOptionPane.ERROR_MESSAGE);

            return;
        }

        // --- 2. VALIDACIÓN DEL DNI (8 Números y 1 Letra Mayuscula) ---
        if (!dni.matches("\\d{8}[A-Z]")) {
            javax.swing.JOptionPane.showMessageDialog(null,
                    "El DNI debe tener 8 números seguidos de una letra MAYÚSCULA (ej: 12345678Z).",
                    "Formato DNI Incorrecto", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        // --- 3. VALIDACIÓN DEL TELÉFONO (9 dígitos) ---
        if (!tlf.matches("\\d{9}")) {
            javax.swing.JOptionPane.showMessageDialog(null,
                    "El teléfono debe contener exactamente 9 dígitos numéricos.",
                    "Formato Teléfono Incorrecto", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        // --- 4. VALIDACIÓN DEL CORREO ---
        if (!correo.matches("^.+@.+\\..+$")) {
            javax.swing.JOptionPane.showMessageDialog(null,
                    "El correo no es válido. Debe contener '@' y un dominio (ej: usuario@mail.com).",
                    "Formato Correo Incorrecto", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        // --- 5. VALIDACIÓN DE LA FECHA (Anterior a la actual) ---
        try {
            java.util.Date fechaElegida = vNuevoMonitor.jDateFecha.getDate();
            java.util.Date fechaHoy = new java.util.Date();

            if (fechaElegida == null) {
                javax.swing.JOptionPane.showMessageDialog(null, "Debes seleccionar una fecha.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (fechaElegida.after(fechaHoy)) {
                javax.swing.JOptionPane.showMessageDialog(null,
                        "La fecha de entrada no puede ser futura. Debe ser hoy o anterior.",
                        "Fecha Incorrecta", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (Exception ex) {
            System.out.println("Error validando fecha: " + ex.getMessage());
        }

        Monitor m = new Monitor();
        m.setCodMonitor(cod);
        m.setNombre(nom);
        m.setDni(dni);
        m.setTelefono(tlf);
        m.setCorreo(correo);
        m.setFechaEntrada(fecha);
        m.setNick(nick);

        Session sesion = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = sesion.beginTransaction();
            monitorDAO.insertarMonitor(sesion, m);
            tx.commit();
            vNuevoMonitor.dispose();
            cargarTablaMonitores();
            javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Monitor insertado correctamente.");
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            javax.swing.JOptionPane.showMessageDialog(vNuevoMonitor, "Error al insertar: " + e.getMessage());
        } finally {
            sesion.close();
        }
    }

    private void bajaMonitor() {
        int filaSeleccionada = vMonitores.jTableMonitores.getSelectedRow();
        if (filaSeleccionada == -1) {
            javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Debes seleccionar un monitor.", "Atención", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        String codigo = vMonitores.jTableMonitores.getValueAt(filaSeleccionada, 0).toString();
        String nombre = vMonitores.jTableMonitores.getValueAt(filaSeleccionada, 1).toString();

        int opcion = javax.swing.JOptionPane.showConfirmDialog(vPrincipal, "¿Seguro que quieres dar de baja al monitor " + nombre + "?", "Confirmación", javax.swing.JOptionPane.YES_NO_OPTION);

        if (opcion == javax.swing.JOptionPane.YES_OPTION) {
            Session sesion = sessionFactory.openSession();
            Transaction tx = null;
            try {
                tx = sesion.beginTransaction();
                monitorDAO.borrarMonitor(sesion, codigo);
                tx.commit();
                cargarTablaMonitores();
                javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Monitor eliminado correctamente.");
            } catch (Exception e) {
                if (tx != null) {
                    tx.rollback();
                }
                javax.swing.JOptionPane.showMessageDialog(vPrincipal, "No se puede borrar el monitor (puede que tenga actividades).\nDetalle: " + e.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            } finally {
                sesion.close();
            }
        }
    }

    private void abrirActualizarMonitor() {
        int fila = vMonitores.jTableMonitores.getSelectedRow();
        if (fila == -1) {
            javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Debes seleccionar un monitor.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        String codigo = vMonitores.jTableMonitores.getValueAt(fila, 0).toString();
        String nombre = vMonitores.jTableMonitores.getValueAt(fila, 1).toString();
        String dni = vMonitores.jTableMonitores.getValueAt(fila, 2).toString();
        String tlf = vMonitores.jTableMonitores.getValueAt(fila, 3).toString();
        String correo = vMonitores.jTableMonitores.getValueAt(fila, 4).toString();
        String fechaString = vMonitores.jTableMonitores.getValueAt(fila, 5).toString();
        String nick = vMonitores.jTableMonitores.getValueAt(fila, 6).toString();

        vActualizarMonitor.jTextFieldCodigo.setText(codigo);
        vActualizarMonitor.jTextFieldNombre.setText(nombre);
        vActualizarMonitor.jTextFieldDNI.setText(dni);
        vActualizarMonitor.jTextFieldTelefono.setText(tlf);
        vActualizarMonitor.jTextFieldCorreo.setText(correo);
        vActualizarMonitor.jTextFieldNick.setText(nick);

        try {
            java.text.SimpleDateFormat formato = new java.text.SimpleDateFormat("dd/MM/yyyy");
            java.util.Date fechaDate = formato.parse(fechaString);
            vActualizarMonitor.jDateFecha.setDate(fechaDate);
        } catch (Exception e) {
            vActualizarMonitor.jDateFecha.setDate(null);
        }
        vActualizarMonitor.setLocationRelativeTo(null);
        vActualizarMonitor.setVisible(true);
    }

    private void actualizarMonitorBD() {
        String cod = vActualizarMonitor.jTextFieldCodigo.getText();
        String nom = vActualizarMonitor.jTextFieldNombre.getText();
        String dni = vActualizarMonitor.jTextFieldDNI.getText();
        String tlf = vActualizarMonitor.jTextFieldTelefono.getText();
        String correo = vActualizarMonitor.jTextFieldCorreo.getText();
        String nick = vActualizarMonitor.jTextFieldNick.getText();

        String fecha = "";
        if (vActualizarMonitor.jDateFecha.getDate() != null) {
            java.text.SimpleDateFormat formato = new java.text.SimpleDateFormat("dd/MM/yyyy");
            fecha = formato.format(vActualizarMonitor.jDateFecha.getDate());
        }
        
        //---- 1. VALIDACIÓN de que todos los campos son correctos -----
        if (nom.isEmpty() || dni.isEmpty() || tlf.isEmpty() || correo.isEmpty() || nick.isEmpty()) {

            // Muestra el mensaje de error en ventana emergente
            javax.swing.JOptionPane.showMessageDialog(null,
                    "Todos los campos son obligatorios.\nPor favor, rellene el formulario completo.",
                    "Error de Datos",
                    javax.swing.JOptionPane.ERROR_MESSAGE);

            return;
        }
        
     //--- VALIDACIÓN DNI ---
    if (!dni.matches("\\d{8}[A-Z]")) {
        javax.swing.JOptionPane.showMessageDialog(null, "El DNI es incorrecto al actualizar.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        return; 
    }

    // --- VALIDACIÓN TLF ---
    if (!tlf.matches("\\d{9}")) {
        javax.swing.JOptionPane.showMessageDialog(null, "El teléfono debe tener 9 dígitos.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        return;
    }

    // --- VALIDACIÓN TLF ---
    if (!correo.matches("^.+@.+\\..+$")) {
        javax.swing.JOptionPane.showMessageDialog(null, "El correo no es válido.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    // --- 5. VALIDACIÓN DE LA FECHA (Anterior a la actual) ---
        try {
            java.util.Date fechaElegida = vActualizarMonitor.jDateFecha.getDate();
            java.util.Date fechaHoy = new java.util.Date();

            if (fechaElegida == null) {
                javax.swing.JOptionPane.showMessageDialog(null, "Debes seleccionar una fecha.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (fechaElegida.after(fechaHoy)) {
                javax.swing.JOptionPane.showMessageDialog(null,
                        "La fecha de entrada no puede ser futura. Debe ser hoy o anterior.",
                        "Fecha Incorrecta", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (Exception ex) {
            System.out.println("Error validando fecha: " + ex.getMessage());
        }
        
        Monitor m = new Monitor();
        m.setCodMonitor(cod);
        m.setNombre(nom);
        m.setDni(dni);
        m.setTelefono(tlf);
        m.setCorreo(correo);
        m.setFechaEntrada(fecha);
        m.setNick(nick);

        Session sesion = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = sesion.beginTransaction();
            monitorDAO.actualizarMonitor(sesion, m);
            tx.commit();
            vActualizarMonitor.dispose();
            cargarTablaMonitores();
            javax.swing.JOptionPane.showMessageDialog(vPrincipal, "Monitor actualizado correctamente.");
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            javax.swing.JOptionPane.showMessageDialog(vActualizarMonitor, "Error al actualizar: " + e.getMessage());
        } finally {
            sesion.close();
        }
    }
}
