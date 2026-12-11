package data;


import models.Mascota;
import models.Visita;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VisitaJdbcDAO implements DAO<Visita> {


    private DataSource ds;


    public VisitaJdbcDAO(DataSource ds) {
        this.ds = ds;
    }

    public DataSource datasrc() {
        return this.ds;
    }


    @Override
    public Optional<Visita> findById(Long id) {
        String sql = "select * from visita where id=?";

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
    public List<Visita> findAll() {
        String sql = "select * from visita";
        List<Visita> visitas = new ArrayList<>();

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                visitas.add(mapper(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return visitas;
    }


    /**
     * Inserta una nueva visita en la base de datos y le asigna el identificador
     * generado.
     *
     * @param obj visita a guardar; debe tener una mascota asociada con identificador
     * @return la visita guardada con su identificador actualizado
     * @throws IllegalArgumentException si la visita no tiene mascota o la mascota no tiene id
     * @throws RuntimeException si ocurre un error de SQL
     */
    @Override
    public Visita save(Visita obj) {
        validarMascota(obj);

        String sql = "insert into visita (fecha, motivo, importe, mascota_id) VALUES (?,?,?,?)";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setDate(1, obj.getFecha());
            pst.setString(2, obj.getMotivo());
            pst.setBigDecimal(3, obj.getImporte());
            pst.setInt(4, obj.getMascota().getId());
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
     * Actualiza en la base de datos los datos de una visita existente.
     *
     * @param entity visita con los datos actualizados; debe tener identificador
     * @throws IllegalArgumentException si la visita no tiene mascota o la mascota no tiene id
     * @throws RuntimeException si ocurre un error de SQL
     */
    @Override
    public void update(Visita entity) {
        validarMascota(entity);

        String sql = "update visita set fecha=?, motivo=?, importe=?, mascota_id=? where id=?";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setDate(1, entity.getFecha());
            pst.setString(2, entity.getMotivo());
            pst.setBigDecimal(3, entity.getImporte());
            pst.setInt(4, entity.getMascota().getId());
            pst.setInt(5, entity.getId());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Elimina de la base de datos la visita con el identificador indicado.
     *
     * @param id identificador de la visita a eliminar
     * @throws RuntimeException si ocurre un error de SQL
     */
    @Override
    public void deleteById(Long id) {
        String sql = "delete from visita where id=?";

        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Convierte la fila actual del {@link ResultSet} en una {@link Visita}.
     * La mascota asociada se crea únicamente con su identificador; si se
     * necesitan todos sus datos puede consultarse con {@link MascotaJdbcDAO}.
     *
     * @param rs resultado de la consulta posicionado en la fila a leer
     * @return la visita con los datos de la fila
     * @throws SQLException si ocurre un error al acceder a las columnas
     */
    private Visita mapper(ResultSet rs) throws SQLException {
        Mascota mascota = new Mascota();
        mascota.setId(rs.getInt("mascota_id"));

        Visita visita = new Visita();
        visita.setId(rs.getInt("id"));
        visita.setFecha(rs.getDate("fecha"));
        visita.setMotivo(rs.getString("motivo"));
        visita.setImporte(rs.getBigDecimal("importe"));
        visita.setMascota(mascota);


        return visita;
    }

    private void validarMascota(Visita visita) {
        if (visita.getMascota() == null || visita.getMascota().getId() <= 0) {
            throw new IllegalArgumentException("La visita debe tener una mascota asociada con un id válido");
        }
    }
}
