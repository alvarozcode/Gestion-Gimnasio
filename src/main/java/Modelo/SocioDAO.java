package Modelo;

import java.util.List;
import org.hibernate.HibernateException;
import org.hibernate.Session;

/**
 * Clase DAO (Data Access Object) para la gestión de la entidad Socio.
 * Controla las operaciones CRUD, el cálculo de IDs y la gestión de la 
 * inscripción de socios en actividades (relación Muchos a Muchos).
 * * @author alvar
 */
public class SocioDAO {

    /**
     * Inserta un objeto Socio en la base de datos.
     * * @param session La sesión activa de Hibernate.
     * @param socio El objeto Socio a persistir.
     */
    public void insertaSocio(Session session, Socio socio) {
        session.persist(socio); 
    }
    
    /**
     * Recupera el listado completo de todos los socios registrados.
     * * @param sesion La sesión activa de Hibernate.
     * @return Una lista de objetos Socio.
     */
    public List<Modelo.Socio> listaSocios(Session sesion) {
        org.hibernate.query.Query<Modelo.Socio> q = sesion.createQuery("FROM Socio", Modelo.Socio.class);
        return q.getResultList();
    }
    
    /**
     * Método alternativo para insertar un nuevo socio (alias de insertaSocio).
     * * @param sesion La sesión activa de Hibernate.
     * @param s El objeto Socio a guardar.
     */
    public void insertarSocio(org.hibernate.Session sesion, Modelo.Socio s) {
        sesion.persist(s); 
    }

    /**
     * Calcula el siguiente número de socio disponible siguiendo el formato 'S' + 3 dígitos.
     * Ejemplo: Si el último es S010, devuelve S011.
     * * @param sesion La sesión activa de Hibernate.
     * @return Un String con el nuevo código generado (ej: "S001").
     */
    public String obtenerNuevoNumeroSocio(org.hibernate.Session sesion) {
        String hql = "SELECT MAX(s.numeroSocio) FROM Socio s";
        org.hibernate.query.Query q = sesion.createQuery(hql);
        String ultimoCodigo = (String) q.uniqueResult();
        
        // 1. Si la tabla está vacía, empezamos por S001
        if (ultimoCodigo == null) {
            return "S001";
        }
        
        try {
            // 2. Si el último es "S010", le quitamos la primera letra ('S')
            String parteNumerica = ultimoCodigo.substring(1); // Nos queda "010"
            
            // 3. Lo convertimos a número y sumamos 1
            int numero = Integer.parseInt(parteNumerica);     // Se convierte en 10
            numero++;                                         // Se convierte en 11
            
            // 4. Lo ponemos en el formato del principio "S" + número con 3 cifras (rellena con ceros)
            return String.format("S%03d", numero);            // Devuelve "S011"
            
        } catch (Exception e) {
            System.out.println("Error calculando ID socio: " + e.getMessage());
            return "S999"; // Valor de error
        }
    }
    
    /**
     * Elimina un socio de la base de datos utilizando su número de socio.
     * * @param sesion La sesión activa de Hibernate.
     * @param numeroSocio El identificador del socio a borrar (ej: "S001").
     */
    public void borrarSocio(org.hibernate.Session sesion, String numeroSocio) {
        String hql = "DELETE FROM Socio WHERE numeroSocio = :numeroSocio";
        org.hibernate.query.Query q = sesion.createQuery(hql);
        q.setParameter("numeroSocio", numeroSocio);
        q.executeUpdate();
    }
    
    /**
     * Actualiza los datos personales de un socio existente.
     * * @param sesion La sesión activa de Hibernate.
     * @param s El objeto Socio con los datos modificados.
     */
    public void actualizarSocio(org.hibernate.Session sesion, Modelo.Socio s) {
        sesion.merge(s);
    }
    
    /**
     * Recupera un socio específico y carga obligatoriamente sus actividades asociadas.
     * Utiliza 'LEFT JOIN FETCH' para evitar excepciones de carga perezosa
     * al acceder después a la lista de actividades.
     * * @param sesion La sesión activa de Hibernate.
     * @param numSocio El número del socio a buscar.
     * @return El objeto Socio con su lista de actividades inicializada.
     */
    public Modelo.Socio obtenerSocioConActividades(org.hibernate.Session sesion, String numSocio) {
        String hql = "SELECT s FROM Socio s LEFT JOIN FETCH s.actividades WHERE s.numeroSocio = :numSocio";
        org.hibernate.query.Query q = sesion.createQuery(hql, Modelo.Socio.class);
        q.setParameter("numSocio", numSocio);
        return (Modelo.Socio) q.uniqueResult();
    }
    
    /**
     * Inscribe a un socio en una actividad (Relación Muchos a Muchos).
     * Actualiza ambas partes de la relación y guarda los cambios.
     * * @param sesion La sesión activa de Hibernate.
     * @param s El socio que se va a inscribir.
     * @param a La actividad en la que se inscribe.
     */
    public void inscribirSocio(org.hibernate.Session sesion, Modelo.Socio s, Modelo.Actividad a) {
        s.getActividades().add(a); // Añadimos la actividad al socio
        a.getSocios().add(s);      // Añadimos el socio a la actividad (bidireccional)
        sesion.merge(s);           // Guardamos el cambio
    }
    
    /**
     * Da de baja a un socio de una actividad específica.
     * Elimina la relación en ambas direcciones.
     * * @param sesion La sesión activa de Hibernate.
     * @param s El socio que se desapunta.
     * @param a La actividad de la que se borra.
     */
    public void desinscribirSocio(org.hibernate.Session sesion, Modelo.Socio s, Modelo.Actividad a) {
        s.getActividades().remove(a);
        a.getSocios().remove(s);
        sesion.merge(s);
    }
}