package repositories;

import models.Mascota;
import models.Visita;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class RepositorioMascota implements RepositorioMascotaInter{

    private final SessionFactory sessionFactory;

    public RepositorioMascota(SessionFactory sf) {
        this.sessionFactory = sf;
    }
    @Override
    public Mascota guardar(Mascota p) {
        return sessionFactory.getCurrentSession().merge(p);
    }


    @Override
    public void eliminar(Integer id) {
        var session = sessionFactory.getCurrentSession();
        Mascota p = session.find(Mascota.class, id);
        if (p != null) {
            session.remove(p);
        }
    }

    @Override
    public Optional<Mascota> buscarPorId(Integer id) {

        return Optional.ofNullable(
                sessionFactory.getCurrentSession().find(Mascota.class, id));

    }

    @Override
    public List<Mascota> buscarTodos() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Mascota", Mascota.class)
                .getResultList();

    }
}
