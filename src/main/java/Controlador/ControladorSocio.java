package Controlador;

import Modelo.Socio;
import Modelo.SocioDAO;
import Vista.VistaActualizarSocio;
import Vista.VistaNuevoSocio;
import Vista.VistaPrincipal;
import Vista.VistaSocios;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

public class ControladorSocio implements ActionListener {

    private final SessionFactory sessionFactory;
    private final VistaPrincipal vPrincipal;
    private final VistaSocios vSocios;

    // Ventanas emergentes
    private VistaNuevoSocio vNuevoSocio;
    private VistaActualizarSocio vActualizarSocio;

    private final SocioDAO socioDAO;
    
    // FORMATO DE FECHA (Fundamental para que coincida con tu String en Socio.java)
    private final SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");

    public ControladorSocio(SessionFactory sessionFactory, VistaPrincipal vPrincipal, VistaSocios vSocios) {
        this.sessionFactory = sessionFactory;
        this.vPrincipal = vPrincipal;
        this.vSocios = vSocios;
        this.socioDAO = new SocioDAO();

        // Inicializamos las ventanas emergentes (Modales = true)
        this.vNuevoSocio = new VistaNuevoSocio(vPrincipal, true);
        this.vActualizarSocio = new VistaActualizarSocio(vPrincipal, true);

        addListeners();
    }

    private void addListeners() {
        // Panel Principal
        vSocios.jButtonNuevoSocio.addActionListener(this);
        vSocios.jButtonBajaSocio.addActionListener(this);
        vSocios.jButtonActualizarSocio.addActionListener(this);

        // Ventana Nuevo Socio
        vNuevoSocio.jButtonInsertar.addActionListener(this);
        vNuevoSocio.jButtonCancelar.addActionListener(this);

        // Ventana Actualizar Socio
        vActualizarSocio.jButtonActualizar.addActionListener(this);
        vActualizarSocio.jButtonCancelar.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "NuevoSocio":
                abrirNuevoSocio();
                break;
            case "InsertarSocio":
                insertarSocioBD();
                break;
            case "CancelarSocio":
                vNuevoSocio.dispose();
                break;
            case "BajaSocio":
                bajaSocio();
                break;
            case "ActualizarSocio":
                abrirActualizarSocio();
                break;
            case "ConfirmarActualizarSocio":
                actualizarSocioBD();
                break;
            case "CancelarActualizarSocio":
                vActualizarSocio.dispose();
                break;
        }
    }

    // --- MÉTODOS LÓGICOS ---
    public void cargarTablaSocios() {
        GestionTablasSocio.inicializarTablaSocios(vSocios);
        GestionTablasSocio.dibujarTablaSocios(vSocios);
        
        Session sesion = sessionFactory.openSession();
        try {
            List<Socio> lista = socioDAO.listaSocios(sesion);
            GestionTablasSocio.vaciarTablaSocios();
            GestionTablasSocio.rellenarTablaSocios(lista);
        } catch (Exception e) {
            System.out.println("Error al cargar socios: " + e.getMessage());
            e.printStackTrace();
        } finally {
            sesion.close();
        }
    }

    private void abrirNuevoSocio() {
        //Limpiamos los campos
        vNuevoSocio.jTextFieldNombre.setText("");
        vNuevoSocio.jTextFieldDNI.setText("");
        vNuevoSocio.jTextFieldTelefono.setText("");
        vNuevoSocio.jTextFieldCorreo.setText("");
        
        //Limpiamos fechas
        if (vNuevoSocio.jDateFechaEntrada != null) vNuevoSocio.jDateFechaEntrada.setDate(new Date()); 
        if (vNuevoSocio.jDateFechaNac != null) vNuevoSocio.jDateFechaNac.setDate(null);
        
        vNuevoSocio.jComboBoxCategoria.setSelectedIndex(0);

        //Calculamos nuevo código
        Session sesion = sessionFactory.openSession();
        try {
            String nuevoNum = socioDAO.obtenerNuevoNumeroSocio(sesion);
            vNuevoSocio.jTextFieldNumeroSocio.setText(nuevoNum);
        } catch (Exception e) {
            System.out.println("Error al calcular num socio: " + e.getMessage());
        } finally {
            sesion.close();
        }
        
        vNuevoSocio.setLocationRelativeTo(null);
        vNuevoSocio.setVisible(true);
    }

    private void insertarSocioBD() {
  
        String num = vNuevoSocio.jTextFieldNumeroSocio.getText().trim();
        String nom = vNuevoSocio.jTextFieldNombre.getText().trim();
        String dni = vNuevoSocio.jTextFieldDNI.getText().trim();
        String tlf = vNuevoSocio.jTextFieldTelefono.getText().trim();
        String mail = vNuevoSocio.jTextFieldCorreo.getText().trim();
        
        String catString = (String) vNuevoSocio.jComboBoxCategoria.getSelectedItem();
        Character cat = catString.charAt(0);

        // Cogemos las fechas como objetos DATE del calendario
        Date fechaAltaDate = vNuevoSocio.jDateFechaEntrada.getDate();
        Date fechaNacDate = vNuevoSocio.jDateFechaNac.getDate(); 

        // 1. VALIDACIÓN (Usamos los objetos Date para calcular)
        if (!validarDatos(nom, dni, tlf, mail, fechaAltaDate, fechaNacDate, cat)) {
            return; 
        }

        String strFechaAlta = formatoFecha.format(fechaAltaDate);
        String strFechaNac = formatoFecha.format(fechaNacDate);

        //Creo el nuevo objeto
        Socio s = new Socio();
        s.setNumeroSocio(num);
        s.setNombre(nom);
        s.setDni(dni);
        s.setTelefono(tlf);
        s.setCorreo(mail);
        
        s.setFechaEntrada(strFechaAlta);    
        s.setFechaNacimiento(strFechaNac);  
        
        s.setCategoria(cat);

        //Guardo en BD
        Session sesion = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = sesion.beginTransaction();
            socioDAO.insertarSocio(sesion, s);
            tx.commit();
            
            vNuevoSocio.dispose();
            cargarTablaSocios();
            JOptionPane.showMessageDialog(vPrincipal, "Socio insertado correctamente.");
            
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            JOptionPane.showMessageDialog(vNuevoSocio, "Error al guardar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            sesion.close();
        }
    }

    private void abrirActualizarSocio() {
        int fila = vSocios.jTableSocios.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(vPrincipal, "Debes seleccionar un socio de la tabla.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Recuperamos datos de la tabla
        String num = vSocios.jTableSocios.getValueAt(fila, 0).toString();
        String nom = vSocios.jTableSocios.getValueAt(fila, 1).toString();
        String dni = vSocios.jTableSocios.getValueAt(fila, 2).toString();
        String tlf = vSocios.jTableSocios.getValueAt(fila, 3).toString();
        String mail = vSocios.jTableSocios.getValueAt(fila, 4).toString();
        
        Object objFechaNac = vSocios.jTableSocios.getValueAt(fila, 5);
        Object objFechaAlta = vSocios.jTableSocios.getValueAt(fila, 6);
        
        String cat = vSocios.jTableSocios.getValueAt(fila, 7).toString();

        // Rellenamos la ventana ACTUALIZAR
        vActualizarSocio.jTextFieldNumeroSocio.setText(num);
        vActualizarSocio.jTextFieldNombre.setText(nom);
        vActualizarSocio.jTextFieldDNI.setText(dni);
        vActualizarSocio.jTextFieldTelefono.setText(tlf);
        vActualizarSocio.jTextFieldCorreo.setText(mail);

        // Conversión de String a Date
        try {
            if (objFechaNac != null) {
                // Si es un String tipo "20/01/2000", lo parseamos
                vActualizarSocio.jDateFechaNac.setDate(formatoFecha.parse(objFechaNac.toString()));
            }
            if (objFechaAlta != null) {
                vActualizarSocio.jDateFechaEntrada.setDate(formatoFecha.parse(objFechaAlta.toString()));
            }
        } catch (Exception e) {
            System.out.println("Error parseando fechas al abrir actualizar: " + e.getMessage());
        }

        vActualizarSocio.jComboBoxCategoria.setSelectedItem(cat);
        
        vActualizarSocio.setLocationRelativeTo(null);
        vActualizarSocio.setVisible(true);
    }

    private void actualizarSocioBD() {
        String num = vActualizarSocio.jTextFieldNumeroSocio.getText().trim();
        String nom = vActualizarSocio.jTextFieldNombre.getText().trim();
        String dni = vActualizarSocio.jTextFieldDNI.getText().trim();
        String tlf = vActualizarSocio.jTextFieldTelefono.getText().trim();
        String mail = vActualizarSocio.jTextFieldCorreo.getText().trim();
        
        String catString = (String) vActualizarSocio.jComboBoxCategoria.getSelectedItem();
        Character cat = catString.charAt(0);

        Date fechaAltaDate = vActualizarSocio.jDateFechaEntrada.getDate();
        Date fechaNacDate = vActualizarSocio.jDateFechaNac.getDate();

        if (!validarDatos(nom, dni, tlf, mail, fechaAltaDate, fechaNacDate, cat)) {
            return;
        }

        String strFechaAlta = formatoFecha.format(fechaAltaDate);
        String strFechaNac = formatoFecha.format(fechaNacDate);

        Socio s = new Socio();
        s.setNumeroSocio(num); 
        s.setNombre(nom);
        s.setDni(dni);
        s.setTelefono(tlf);
        s.setCorreo(mail);

        s.setFechaEntrada(strFechaAlta);
        s.setFechaNacimiento(strFechaNac);
        
        s.setCategoria(cat);

        Session sesion = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = sesion.beginTransaction();
            socioDAO.actualizarSocio(sesion, s);
            tx.commit();
            
            vActualizarSocio.dispose();
            cargarTablaSocios();
            JOptionPane.showMessageDialog(vPrincipal, "Socio actualizado correctamente.");
            
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            JOptionPane.showMessageDialog(vActualizarSocio, "Error al actualizar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            sesion.close();
        }
    }

    private void bajaSocio() {
        int filaSeleccionada = vSocios.jTableSocios.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(vPrincipal, "Debes seleccionar un socio para dar de baja.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String numero = vSocios.jTableSocios.getValueAt(filaSeleccionada, 0).toString();
        String nombre = vSocios.jTableSocios.getValueAt(filaSeleccionada, 1).toString();

        int opcion = JOptionPane.showConfirmDialog(vPrincipal, 
                "¿Estás seguro de eliminar al socio " + nombre + "?\nEsta acción no se puede deshacer.", 
                "Confirmar Baja", JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION) {
            Session sesion = sessionFactory.openSession();
            Transaction tx = null;
            try {
                tx = sesion.beginTransaction();
                socioDAO.borrarSocio(sesion, numero);
                tx.commit();
                cargarTablaSocios();
                JOptionPane.showMessageDialog(vPrincipal, "Socio eliminado.");
            } catch (Exception e) {
                if (tx != null) tx.rollback();
                JOptionPane.showMessageDialog(vPrincipal, "No se puede borrar (posiblemente tenga actividades asociadas).\nDetalle: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                sesion.close();
            }
        }
    }


    // MÉTODO PRIVADO DE VALIDACIÓN
    private boolean validarDatos(String nom, String dni, String tlf, String mail, Date fAlta, Date fNac, Character categoria) {
        
        if (nom.isEmpty() || dni.isEmpty() || tlf.isEmpty() || mail.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Todos los campos obligatorios deben estar rellenos.", "Faltan Datos", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Validamos que los objetos Date no sean nulos antes de hacer nada más
        if (fAlta == null || fNac == null) {
             JOptionPane.showMessageDialog(null, "Las fechas de Alta y Nacimiento son obligatorias.", "Faltan Fechas", JOptionPane.ERROR_MESSAGE);
             return false;
        }

        if (!dni.matches("\\d{8}[A-Z]")) {
            JOptionPane.showMessageDialog(null, "El DNI debe tener 8 números y 1 letra MAYÚSCULA (Ej: 12345678Z).", "DNI Incorrecto", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!mail.matches("^.+@.+\\..+$")) {
            JOptionPane.showMessageDialog(null, "El correo no es válido.", "Correo Incorrecto", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!tlf.matches("\\d{9}")) {
            JOptionPane.showMessageDialog(null, "El teléfono debe tener 9 dígitos numéricos.", "Teléfono Incorrecto", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (fAlta.after(new Date())) {
            JOptionPane.showMessageDialog(null, "La fecha de alta no puede ser futura.", "Fecha Incorrecta", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Cálculo de la edad
        Calendar cNac = Calendar.getInstance();
        cNac.setTime(fNac);
        Calendar cHoy = Calendar.getInstance(); 

        int edad = cHoy.get(Calendar.YEAR) - cNac.get(Calendar.YEAR);
        if (cHoy.get(Calendar.DAY_OF_YEAR) < cNac.get(Calendar.DAY_OF_YEAR)) {
            edad--;
        }

        if (edad < 18) {
            JOptionPane.showMessageDialog(null, "El socio debe ser mayor de edad (+18).\nEdad calculada: " + edad, "Restricción de Edad", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Convertimos a String 
        String catValida = "ABCDE";
        
        // Comprobamos si la categoría introducida está dentro de "ABCDE"
        if (categoria == null || catValida.indexOf(Character.toUpperCase(categoria)) == -1) {
             JOptionPane.showMessageDialog(null, 
                "La categoría debe ser A, B, C, D o E.\nCategoría introducida: " + categoria, 
                "Categoría Incorrecta", JOptionPane.ERROR_MESSAGE);
             return false;
        }

        return true; 
    }
}