package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * Clase DAO (Data Access Object) encargada de gestionar las operaciones de base de datos
 * para la entidad Monitor.
 * Realiza operaciones de creación, lectura, actualización y borrado (CRUD), así como
 * cálculos de códigos automáticos.
 * * @author alvaro
 */
public class MonitorDAO {
    
    /**
     * Obtiene las actividades que imparte un monitor específico buscando por su DNI.
     * Realiza un JOIN entre la entidad Monitor y su conjunto de Actividades.
     * * @param sesion La sesión activa de Hibernate.
     * @param dni El DNI del monitor del que queremos saber sus clases.
     * @return Una lista de arrays de Objetos con el nombre, día y hora de las actividades.
     */
    public static List<Object[]> actividadesPorMonitor(Session sesion, String dni) {
        Query<Object[]> monitores = sesion.createQuery("SELECT a.nombre, a.dia, a.hora FROM Monitor m JOIN m.actividadSet a where m.dni =:dni", Object[].class);
        monitores.setParameter("dni", dni);
        return monitores.getResultList();
    }
    
    /**
     * Recupera el listado completo de monitores registrados en la base de datos.
     * * @param sesion La sesión activa de Hibernate.
     * @return Una lista de objetos de la clase Monitor.
     */
    public List<Modelo.Monitor> listaMonitores(Session sesion) {
        Query<Modelo.Monitor> q = sesion.createQuery("FROM Monitor", Modelo.Monitor.class);
        return q.getResultList();
    }
    
    /**
     * Inserta un nuevo monitor en la base de datos.
     * * @param sesion La sesión activa de Hibernate.
     * @param m El objeto Monitor con los datos rellenos listo para ser persistido.
     */
    public void insertarMonitor(org.hibernate.Session sesion, Modelo.Monitor m) {
        sesion.persist(m);
    }

    /**
     * Calcula automáticamente el siguiente código disponible para un monitor.
     * El formato es la letra 'M' seguida de tres dígitos (ej: M001, M010, M100).
     * Busca el máximo actual y le suma uno.
     * * @param sesion La sesión activa de Hibernate.
     * @return Un String con el nuevo código generado (ej: "M011").
     */
    public String obtenerNuevoCodigo(org.hibernate.Session sesion) {
        // Consultamos el código más alto que existe ahora mismo
        String hql = "SELECT MAX(m.codMonitor) FROM Monitor m";
        org.hibernate.query.Query q = sesion.createQuery(hql);
        String ultimoCodigo = (String) q.uniqueResult();
        
        // Si no hay ninguno, empezamos por M001
        if (ultimoCodigo == null) {
            return "M001";
        }
        
        // Si existe (ej: M010), quitamos la 'M', sumamos 1 y volvemos a poner la 'M'
        int numero = Integer.parseInt(ultimoCodigo.substring(1));
        numero++;
        
        // Formateamos para que siempre tenga 3 dígitos (ej: 1 -> "001")
        return String.format("M%03d", numero);
    }
    
    /**
     * Elimina un monitor de la base de datos utilizando su código identificador.
     * * @param sesion La sesión activa de Hibernate.
     * @param codMonitor El código del monitor a dar de baja (ej: "M005").
     */
    public void borrarMonitor(org.hibernate.Session sesion, String codMonitor) {
        String hql = "DELETE FROM Monitor WHERE codMonitor = :codMonitor";
        org.hibernate.query.Query q = sesion.createQuery(hql);
        q.setParameter("codMonitor", codMonitor);
        q.executeUpdate();
    }
    
    /**
     * Actualiza los datos de un monitor que ya existe en la base de datos.
     * Utiliza el método 'merge' para sincronizar los cambios.
     * * @param sesion La sesión activa de Hibernate.
     * @param m El objeto Monitor con los datos modificados.
     */
    public void actualizarMonitor(org.hibernate.Session sesion, Modelo.Monitor m) {
        // Usamos update o merge de Hibernate
        sesion.merge(m); 
    }
}