package Controlador;

import Vista.VistaActividades;
import Modelo.Actividad;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public class GestionTablasActividades {

    public static DefaultTableModel modeloTablaActividades;

    public static void inicializarTablaActividades(VistaActividades vActividad) {
        modeloTablaActividades = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vActividad.jTableActividades.setModel(modeloTablaActividades);
    }

    public static void dibujarTablaActividades(VistaActividades vActividad) {
        String[] columnas = {
            "ID", "Nombre", "Día", "Hora", "Descripción", "Precio", "Monitor"
        };

        modeloTablaActividades.setColumnIdentifiers(columnas);

        JTable t = vActividad.jTableActividades;
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF); 
        t.getTableHeader().setResizingAllowed(false);
        t.getTableHeader().setReorderingAllowed(false);

        // Anchos estimados
        int[] anchuras = {50, 150, 80, 50, 250, 60, 150};
        TableColumnModel modeloColumna = t.getColumnModel();

        for (int i = 0; i < anchuras.length; i++) {
            TableColumn columna = modeloColumna.getColumn(i);
            columna.setMinWidth(anchuras[i]);
            columna.setPreferredWidth(anchuras[i]);
        }
    }

    public static void vaciarTablaActividades() {
        modeloTablaActividades.setRowCount(0);
    }

    // Método estático para rellenar la tabla con una lista específica
    public static void rellenarTablaActividades(JTable tabla, List<Actividad> lista) {
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();

        // 1. Definimos los nombres de la tabla
        String[] titulos = {"Id", "Nombre", "Día", "Hora", "Descripción", "Precio", "Monitor"};
        modelo.setColumnIdentifiers(titulos);

        int[] anchuras = {50, 150, 80, 50, 250, 60, 150};

        for (int i = 0; i < anchuras.length; i++) {
 
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchuras[i]);
        }

        // 2. Limpiamos las filas antiguas
        modelo.setRowCount(0);

        // 3. Rellenamos con los datos
        for (Actividad a : lista) {
            Object[] fila = new Object[7];

            fila[0] = a.getIdActividad();
            fila[1] = a.getNombre();
            fila[2] = a.getDia();
            fila[3] = a.getHora();
            fila[4] = a.getDescripcion();
            fila[5] = a.getPrecioBaseMes();

            if (a.getMonitorResponsable() != null) {
                fila[6] = a.getMonitorResponsable().getNombre();
            } else {
                fila[6] = "Sin Monitor";
            }

            modelo.addRow(fila);
        }

    }
}
