package Aplicacion;

import Config.HibernateUtil;
import Controlador.ControladorConexion;
import Modelo.Socio;
import Modelo.Actividad;
import Modelo.Monitor;
import static jakarta.persistence.Timeout.s;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import org.hibernate.query.Query;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;
import org.hibernate.Session;
import org.hibernate.SessionFactory;


public class practica0 {

    public static void main(String[] args) {
        // --- CÓDIGO LOOK AND FEEL (Ítem 6 Checklist)
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            System.err.println("No se pudo cargar el diseño Nimbus. Se usará el por defecto.");
        }
        // ---------------------------------------------------

        //Configuro el diseño y arranco la aplicación.
        new ControladorConexion();
    }
}
