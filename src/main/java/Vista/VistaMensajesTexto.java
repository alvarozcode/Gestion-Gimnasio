package Vista;

import java.awt.Component;
import javax.swing.JOptionPane;

public class VistaMensajesTexto {

    /**
     * Método para mostrar mensajes emergentes usando JOptionPane.
     * * @param parent  La ventana sobre la que sale el mensaje (puede ser null)
     * @param mensaje El texto que queremos mostrar
     * @param titulo  El título de la ventanita (si es null, ponemos uno por defecto)
     * @param tipo    El tipo de mensaje: "error", "info", etc.
     */
    public void Mensaje(Component parent, String mensaje, String titulo, String tipo) {
        
        int tipoIcono = JOptionPane.PLAIN_MESSAGE;
        
        // Si el título viene vacío (null), ponemos uno genérico
        if (titulo == null) {
            titulo = "Mensaje de la Aplicación";
        }

        // Traducimos el texto "error" o "info" a las constantes de JOptionPane
        switch (tipo.toLowerCase()) {
            case "error":
                tipoIcono = JOptionPane.ERROR_MESSAGE; //Icono rojo de error
                break;
            case "info":
                tipoIcono = JOptionPane.INFORMATION_MESSAGE; //Icono azul de información
                break;
            case "advertencia":
                tipoIcono = JOptionPane.WARNING_MESSAGE; //Icono amarillo de alerta
                break;
            case "pregunta":
                tipoIcono = JOptionPane.QUESTION_MESSAGE; // Icono de interrogación
                break;
        }

        // Mostramos finalmente la ventana
        JOptionPane.showMessageDialog(parent, mensaje, titulo, tipoIcono);
    }
}