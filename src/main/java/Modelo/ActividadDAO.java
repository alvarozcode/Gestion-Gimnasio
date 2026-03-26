package Modelo;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 * Clase DAO (Data Access Object) para gestionar las operaciones de base de datos
 * relacionadas con la entidad Actividad.
 * Permite realizar operaciones CRUD, búsquedas filtradas, validaciones de horario 
 * y llamadas a procedimientos almacenados.
 */
public class ActividadDAO {

    /**
     * Obtiene una lista de objetos con datos parciales de los socios inscritos en una actividad específica.
     * Utiliza una consulta HQL con JOIN.
     * @param sesion La sesión activa de Hibernate.
     * @param id El identificador de la actividad (ej: "AC01").
     * @return Una lista de arrays de Objetos conteniendo: número de socio, nombre, teléfono y correo.
     */
    public List<Object[]> actividadesID(Session sesion, String id) {
        Query<Object[]> monitores = sesion.createQuery(
            "SELECT s.numeroSocio, s.nombre, s.telefono, s.correo " + 
            "FROM Socio s JOIN s.actividadSet a where a.idActividad= :id", 
            Object[].class);
        monitores.setParameter("id", id);
        return monitores.getResultList();
    }

    /**
     * Recupera todas las actividades registradas en la base de datos.
     * @param sesion La sesión activa de Hibernate.
     * @return Una lista completa de objetos Actividad.
     */
    public List<Modelo.Actividad> listaActividades(Session sesion) {
        Query<Modelo.Actividad> q = sesion.createNamedQuery("Actividad.findAll", Modelo.Actividad.class);
        return q.getResultList();
    }

    /**
     * Inserta una nueva actividad en la base de datos.
     * @param sesion La sesión activa de Hibernate.
     * @param a El objeto Actividad que se desea persistir.
     */
    public void insertarActividad(org.hibernate.Session sesion, Modelo.Actividad a) {
        sesion.persist(a);
    }

    /**
     * Genera automáticamente el siguiente ID disponible para una actividad.
     * Busca el máximo actual (ej: AC05) y devuelve el siguiente (AC06)
     * @param sesion La sesión activa de Hibernate.
     * @return (Ej: "AC06").
     */
    public String obtenerNuevoIdActividad(org.hibernate.Session sesion) {
        String hql = "SELECT MAX(a.idActividad) FROM Actividad a";
        org.hibernate.query.Query q = sesion.createQuery(hql);
        String ultimoId = (String) q.uniqueResult();

        if (ultimoId == null) {
            return "AC01";
        }

        try {
            // Quitamos "AC", convertimos a número y sumamos 1
            int numero = Integer.parseInt(ultimoId.substring(2));
            numero++;
            return String.format("AC%02d", numero); // %02d rellena con ceros (01, 02...)
        } catch (Exception e) {
            return "AC01"; // Valor por defecto ante error de formato
        }
    }

    /**
     * Comprueba si un monitor ya tiene asignada una clase en un día y hora específicos.
     * Se usa para evitar solapamientos (Requisito del Checklist)
     * @param sesion La sesión activa de Hibernate.
     * @param codMonitor El código del monitor a verificar.
     * @param dia El día de la semana (ej: "Lunes").
     * @param hora La hora de la actividad (ej: 17).
     * @return true si el monitor está ocupado, false si está libre.
     */
    public boolean monitorOcupado(org.hibernate.Session sesion, String codMonitor, String dia, int hora) {
        String hql = "FROM Actividad a WHERE a.monitor.codMonitor = :codMonitor AND a.dia = :dia AND a.hora = :hora";
        org.hibernate.query.Query q = sesion.createQuery(hql);
        q.setParameter("codMonitor", codMonitor);
        q.setParameter("dia", dia);
        q.setParameter("hora", hora);

        //Si la lista NO está vacía, es que ya tiene clase a esa hora
        return !q.list().isEmpty();
    }
    
    /**
     * Comprueba conflictos de horario excluyendo una actividad concreta (para ACTUALIZAR).
     * @param sesion Sesión activa
     * @param dniMonitor DNI del monitor
     * @param dia Día de la semana
     * @param hora Hora de la actividad
     * @param idActividadIgnorar ID de la actividad que estamos editando (para que no choque consigo misma)
     * @return TRUE si hay conflicto, FALSE si está libre.
     */
    public boolean existeConflictoMonitor(org.hibernate.Session sesion, String dniMonitor, String dia, String hora, String idActividadIgnorar) {
        try {
            int horaInt = Integer.parseInt(hora);
            
            String hql = "SELECT COUNT(a) FROM Actividad a " +
                         "WHERE a.monitor.dni = :dni " +
                         "AND a.dia = :dia " +
                         "AND a.hora = :hora";
            
            if (idActividadIgnorar != null) {
                hql += " AND a.idActividad != :idIgnorar";
            }

            org.hibernate.query.Query<Long> q = sesion.createQuery(hql, Long.class);
            q.setParameter("dni", dniMonitor);
            q.setParameter("dia", dia);
            q.setParameter("hora", horaInt);
            
            if (idActividadIgnorar != null) {
                q.setParameter("idIgnorar", idActividadIgnorar);
            }

            Long count = q.uniqueResult();
            return count > 0; // Si hay más de 0, es que está ocupado

        } catch (Exception e) {
            System.out.println("Error comprobando horario monitor: " + e.getMessage());
            return false; // Si falla, asumo que no hay conflicto para no bloquear
        }
    }

    /**
     * Elimina una actividad de la base de datos basándose en su identificador.
     * @param sesion La sesión activa de Hibernate.
     * @param idActividad El ID de la actividad a borrar (ej: "AC01").
     */
    public void borrarActividad(org.hibernate.Session sesion, String idActividad) {
        String hql = "DELETE FROM Actividad WHERE idActividad = :id";
        org.hibernate.query.Query q = sesion.createQuery(hql);
        q.setParameter("id", idActividad);
        q.executeUpdate();
    }

    /**
     * Actualiza los datos de una actividad existente.
     * @param sesion La sesión activa de Hibernate.
     * @param a El objeto Actividad con los datos modificados.
     */
    public void actualizarActividad(org.hibernate.Session sesion, Modelo.Actividad a) {
        sesion.merge(a);
    }

    /**
     * Busca actividades filtrando por criterio específico (Nombre, Día, Hora o Monitor).
     * @param sesion La sesión activa de Hibernate.
     * @param criterio El campo por el que se quiere filtrar ("Nombre", "Día", etc.).
     * @param valor El texto o valor que se busca.
     * @return Una lista de actividades que coinciden con la búsqueda.
     */
    public java.util.List<Actividad> buscarActividades(org.hibernate.Session sesion, String criterio, String valor) {
        String hql = "";

        // Construimos la consulta HQL dependiendo de qué haya elegido el usuario
        switch (criterio) {
            case "Nombre":
                hql = "FROM Actividad a WHERE a.nombre LIKE :val";
                break;
            case "Día":
                hql = "FROM Actividad a WHERE a.dia LIKE :val";
                break;
            case "Hora":
                // Truco: Convertimos el número a texto (str) para poder buscar parcialmente
                hql = "FROM Actividad a WHERE str(a.hora) LIKE :val";
                break;
            case "Monitor":
                // Buscamos dentro del objeto monitor, por su nombre
                hql = "FROM Actividad a WHERE a.monitor.nombre LIKE :val";
                break;
            default:
                hql = "FROM Actividad a WHERE a.nombre LIKE :val";
        }

        org.hibernate.query.Query q = sesion.createQuery(hql, Actividad.class);
        q.setParameter("val", "%" + valor + "%"); // Los % son para que busque "contiene"
        return q.getResultList();
    }

    /**
     * Ejecuta un procedimiento almacenado en la base de datos para calcular estadísticas avanzadas
     * de una actividad y muestra el resultado en una ventana emergente.
     * @param sesion La sesión activa de Hibernate.
     * @param idActividad El identificador de la actividad a analizar.
     * @throws Exception Si ocurre un error de SQL o conexión.
     */
    public void obtenerEstadisticas(org.hibernate.Session sesion, String idActividad) throws Exception {
        sesion.doWork(connection -> {
            java.sql.CallableStatement call = null;
            try {
                // 1. Preparamos la llamada
                String sql = "{ call CALCULAR_ESTADISTICAS(?, ?, ?, ?, ?) }";
                call = connection.prepareCall(sql);

                // 2. Entrada (ID)
                call.setString(1, idActividad);

                // 3. Salidas (Tipos de datos)
                call.registerOutParameter(2, java.sql.Types.INTEGER); // Num Socios
                call.registerOutParameter(3, java.sql.Types.DECIMAL); // Edad Media
                call.registerOutParameter(4, java.sql.Types.VARCHAR); // Categoria Moda
                call.registerOutParameter(5, java.sql.Types.DECIMAL); // Ingresos

                // 4. Ejecutar
                call.execute();

                // 5. Leer y mostrar resultados
                int numSocios = call.getInt(2);
                double edadMedia = call.getDouble(3);
                String catModa = call.getString(4);
                double ingresos = call.getDouble(5);

                String mensaje = "ESTADÍSTICAS DE LA ACTIVIDAD\n"
                        + "👥  Socios inscritos:    " + numSocios + "\n"
                        + "🎂  Edad Media:          " + String.format("%.2f", edadMedia) + " años\n"
                        + "🏆  Categoría Top:       " + catModa + "\n"
                        + "💰  Ingresos Mes:        " + String.format("%.2f", ingresos) + " €\n\n";
                javax.swing.JOptionPane.showMessageDialog(null, mensaje, "Estadísticas", javax.swing.JOptionPane.INFORMATION_MESSAGE);

            } catch (java.sql.SQLException e) {
                e.printStackTrace();
                javax.swing.JOptionPane.showMessageDialog(null, "Error SQL: " + e.getMessage());
            } finally {
                if (call != null) try {
                    call.close();
                } catch (Exception ex) {
                }
            }
        });
    }
}