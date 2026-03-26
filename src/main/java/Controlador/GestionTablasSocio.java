package Controlador;

import Vista.VistaSocios;
import Modelo.Socio; 
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public class GestionTablasSocio {

    public static DefaultTableModel modeloTablaSocios;

    public static void inicializarTablaSocios(VistaSocios vSocio) {
        modeloTablaSocios = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vSocio.jTableSocios.setModel(modeloTablaSocios);
    }

    public static void dibujarTablaSocios(VistaSocios vSocio) {

        String[] columnas = {"Núm. Socio", "Nombre", "DNI", "Teléfono", "Correo", "Fecha Nac.", "Fecha Alta", "Categoría"};
        modeloTablaSocios.setColumnIdentifiers(columnas);

        JTable t = vSocio.jTableSocios;
        
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); 
        
        t.getTableHeader().setResizingAllowed(true);
        t.getTableHeader().setReorderingAllowed(false);
        
        int[] anchuras = {70, 200, 90, 90, 200, 90, 90, 70};
        TableColumnModel modeloColumna = t.getColumnModel();
        
        for (int i = 0; i < anchuras.length; i++) {
            TableColumn columna = modeloColumna.getColumn(i);
            columna.setMinWidth(anchuras[i]);
            columna.setPreferredWidth(anchuras[i]);
        }
    }

    public static void vaciarTablaSocios() {
        modeloTablaSocios.setRowCount(0);
    }

    public static void rellenarTablaSocios(List<Socio> socios) {
        //Array de 8,
        Object[] fila = new Object[8];
        
        for (Socio socio : socios) {
            fila[0] = socio.getNumeroSocio(); 
            fila[1] = socio.getNombre();
            fila[2] = socio.getDni();
            fila[3] = socio.getTelefono();
            fila[4] = socio.getCorreo();
            

            fila[5] = socio.getFechaNacimiento(); 
            
            fila[6] = socio.getFechaEntrada(); 
            fila[7] = socio.getCategoria(); 
            
            modeloTablaSocios.addRow(fila);
        }
    }
}