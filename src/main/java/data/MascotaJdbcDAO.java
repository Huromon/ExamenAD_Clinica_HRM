package data;


import models.Mascota;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MascotaJdbcDAO implements DAO<Mascota> {


    private DataSource ds;
    private String Tabla = "mascota";


    public MascotaJdbcDAO(DataSource ds) {
        this.ds = ds;
    }

    public DataSource datasrc() {
        return this.ds;
    }


    @Override
    public Optional<Mascota> findById(Long id) {
        String sql = "select * from mascota where id=?";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.ofNullable(mapper(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }


    @Override
    public List<Mascota> findAll() {
        String sql = "select * from mascota";
        List<Mascota> mascotas = new ArrayList<>();

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                mascotas.add(mapper(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return mascotas;
    }


    /**
     * Inserta una nueva mascota en la base de datos y le asigna el identificador
     * generado.
     *
     * @param obj mascota a guardar
     * @return la mascota guardada con su identificador actualizado
     * @throws RuntimeException si ocurre un error de SQL
     */
    @Override
    public Mascota save(Mascota obj) {
        String sql = "insert into mascota (nombre, especie, fecha_nacimiento, nombre_dueno, telefono_dueno, ultima_visita) " +
                     "VALUES (?,?,?,?,?,?)";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, obj.getNombre());
            pst.setString(2, obj.getEspecie());
            pst.setDate(3, obj.getFecha_nacimiento());
            pst.setString(4, obj.getNombre_dueno());
            pst.setString(5, obj.getTelefono_dueno());
            pst.setDate(6, obj.getUltima_visita());
            pst.executeUpdate();

            try (ResultSet claves = pst.getGeneratedKeys()) {
                if (claves.next()) {
                    obj.setId(claves.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return obj;
    }

    /**
     * Actualiza en la base de datos los datos de una mascota existente.
     *
     * @param entity mascota con los datos actualizados; debe tener identificador
     * @throws RuntimeException si ocurre un error de SQL
     */
    @Override
    public void update(Mascota entity) {
        String sql = "update mascota set nombre=?, especie=?, fecha_nacimiento=?, nombre_dueno=?, " +
                     "telefono_dueno=?, ultima_visita=? where id=?";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, entity.getNombre());
            pst.setString(2, entity.getEspecie());
            pst.setDate(3, entity.getFecha_nacimiento());
            pst.setString(4, entity.getNombre_dueno());
            pst.setString(5, entity.getTelefono_dueno());
            pst.setDate(6, entity.getUltima_visita());
            pst.setInt(7, entity.getId());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Elimina de la base de datos la mascota con el identificador indicado.
     *
     * @param id identificador de la mascota a eliminar
     * @throws RuntimeException si ocurre un error de SQL
     */
    @Override
    public void deleteById(Long id) {
        String sql = "delete from mascota where id=?";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Convierte la fila actual del {@link ResultSet} en una {@link Mascota}.
     *
     * @param rs resultado de la consulta posicionado en la fila a leer
     * @return la mascota con los datos de la fila
     * @throws SQLException si ocurre un error al acceder a las columnas
     */
    private Mascota mapper(ResultSet rs) throws SQLException {
        Mascota mascota = new Mascota();
        mascota.setId(rs.getInt("id"));
        mascota.setNombre(rs.getString("nombre"));
        mascota.setEspecie(rs.getString("especie"));
        mascota.setFecha_nacimiento(rs.getDate("fecha_nacimiento"));
        mascota.setNombre_dueno(rs.getString("nombre_dueno"));
        mascota.setTelefono_dueno(rs.getString("telefono_dueno"));
        mascota.setUltima_visita(rs.getDate("ultima_visita"));
        return mascota;
    }
}
