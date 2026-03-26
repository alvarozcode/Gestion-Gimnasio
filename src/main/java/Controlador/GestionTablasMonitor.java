package Controlador;

import Vista.VistaMonitores;
import Modelo.Monitor; 
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

/**
 * Clase de utilidad para gestionar el diseño y datos de la tabla de Monitores.
 * Se encarga de formatear las columnas y cargar los datos.
 */
public class GestionTablasMonitor {

    // Variable estática para el modelo de la tabla
    public static DefaultTableModel modeloTablaMonitores;

    /**
     * Inicializa el modelo para que no se puedan editar las celdas.
     */
    public static void inicializarTablaMonitores(VistaMonitores vMonitor) {
        modeloTablaMonitores = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Bloquea la edición para que el usuario no escriba en la tabla
            }
        };
        // Asigna el modelo a la tabla pública de la vista
        vMonitor.jTableMonitores.setModel(modeloTablaMonitores);
    }

    /**
     * Dibuja las columnas y establece los anchos visuales.
     */
    public static void dibujarTablaMonitores(VistaMonitores vMonitor) {
        String[] columnas = {"Código", "Nombre", "DNI", "Teléfono", "Correo", "Fecha Inc.", "Nick"};
        
        modeloTablaMonitores.setColumnIdentifiers(columnas);

        JTable t = vMonitor.jTableMonitores;
        
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); 
        
        t.getTableHeader().setResizingAllowed(true); // Permitimos redimensionar si el usuario quiere
        t.getTableHeader().setReorderingAllowed(false); // No permitimos mover columnas de sitio
        
        int[] anchuras = {80, 250, 100, 100, 200, 100, 50};
        TableColumnModel modeloColumna = t.getColumnModel();
        
        for (int i = 0; i < anchuras.length; i++) {
            TableColumn columna = modeloColumna.getColumn(i);
            columna.setMinWidth(anchuras[i]);
            columna.setPreferredWidth(anchuras[i]);
        }
    }

    /**
     * Vacía la tabla visualmente.
     */
    public static void vaciarTablaMonitores() {
        modeloTablaMonitores.setRowCount(0);
    }

    /**
     * Rellena la tabla con los datos que vienen de la base de datos.
     */
    public static void rellenarTablaMonitores(List<Monitor> monitores) {
        Object[] fila = new Object[7];
        
        for (Monitor monitor : monitores) {
            fila[0] = monitor.getCodMonitor();
            fila[1] = monitor.getNombre();
            fila[2] = monitor.getDni();
            fila[3] = monitor.getTelefono();
            fila[4] = monitor.getCorreo();
            fila[5] = monitor.getFechaEntrada(); 
            fila[6] = monitor.getNick();
            
            modeloTablaMonitores.addRow(fila);
        }
    }
}