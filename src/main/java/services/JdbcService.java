package services;

import data.MascotaJdbcDAO;
import data.VisitaJdbcDAO;
import models.Mascota;
import models.Visita;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Servicio de acceso a datos mediante JDBC.
 */
public class JdbcService {

    /** Resultado con el importe total facturado por una mascota. */
    public record ImporteTotalMascota(int idMascota, String nombreMascota, BigDecimal importeTotal) {
    }

    private final DataSource ds;
    private final MascotaJdbcDAO mascotaJdbcDAO;
    private final VisitaJdbcDAO visitaJdbcDAO;

    public JdbcService(DataSource ds) {
        this.ds = ds;
        this.mascotaJdbcDAO = new MascotaJdbcDAO(ds);
        this.visitaJdbcDAO = new VisitaJdbcDAO(ds);
    }

    /**
     * Importa en la base de datos las mascotas y visitas del fichero
     * {@code mascotas.json}.
     *
     * <p>Primero inserta todas las mascotas y, una vez creadas, inserta todas
     * las visitas. El identificador generado por la base de datos al guardar
     * cada mascota queda actualizado en el objeto compartido con sus visitas,
     * de modo que las claves foráneas se relacionan correctamente.</p>
     *
     * <p>No se importan mascotas que ya existan en la base de datos con el
     * mismo nombre y nombre de dueño (sin distinguir mayúsculas/minúsculas).
     * Tampoco se importan las visitas de esas mascotas duplicadas.</p>
     *
     * @throws RuntimeException si ocurre un error de SQL durante la importación
     */
    public void importarMascotasJson() {
        FicheroService ficheroService = new FicheroService();
        ficheroService.leerMascotasJson();

        List<Mascota> mascotas = ficheroService.getMascotas();
        List<Visita> visitas = ficheroService.getVisitas();

        Set<String> clavesExistentes = new HashSet<>();
        for (Mascota mascota : mascotaJdbcDAO.findAll()) {
            clavesExistentes.add(claveMascota(mascota));
        }

        // Se usa identidad para no depender de equals de las entidades.
        Set<Mascota> mascotasNuevas = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Mascota mascota : mascotas) {
            if (clavesExistentes.add(claveMascota(mascota))) {
                mascotasNuevas.add(mascota);
            }
        }

        // 1. Primero se crean las mascotas que no existen todavía.
        for (Mascota mascota : mascotasNuevas) {
            mascotaJdbcDAO.save(mascota);
        }

        // 2. Después se crean las visitas solo de las mascotas importadas.
        for (Visita visita : visitas) {
            if (visita.getMascota() != null && mascotasNuevas.contains(visita.getMascota())) {
                visitaJdbcDAO.save(visita);
            }
        }
    }

    private static String claveMascota(Mascota mascota) {
        return normalizar(mascota.getNombre()) + "|" + normalizar(mascota.getNombre_dueno());
    }

    private static String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Añade una visita a la base de datos.
     *
     * @param visita visita a guardar; debe tener una mascota asociada con id válido
     * @return la visita guardada con su identificador actualizado
     * @throws IllegalArgumentException si la visita no tiene una mascota válida
     * @throws RuntimeException si ocurre un error de SQL
     */
    public Visita agregarVisita(Visita visita) {
        return visitaJdbcDAO.save(visita);
    }

    /**
     * Devuelve una lista con el importe total de las visitas de cada mascota.
     * Las mascotas sin visitas aparecen con un importe total de cero.
     *
     * @return lista de importes totales ordenada por identificador de mascota
     * @throws RuntimeException si ocurre un error de SQL
     */
    public List<ImporteTotalMascota> obtenerImporteTotalPorMascota() {
        String sql = "select m.id, m.nombre, coalesce(sum(v.importe), 0) as total " +
                     "from mascota m " +
                     "left join visita v on v.mascota_id = m.id " +
                     "group by m.id, m.nombre " +
                     "order by m.id";

        List<ImporteTotalMascota> resultado = new ArrayList<>();

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                resultado.add(new ImporteTotalMascota(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getBigDecimal("total")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resultado;
    }
}
