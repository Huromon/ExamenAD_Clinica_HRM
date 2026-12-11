package repositories;

import models.Visita;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class RepositorioVisita implements RepositorioVisitaInter  {

    private final SessionFactory sessionFactory;

    public RepositorioVisita(SessionFactory sf) {
        this.sessionFactory = sf;
    }

    public List<Visita> visitaCara(BigDecimal importe) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Visita e WHERE e.importe > :importeAlto ORDER BY e.importe DESC ", Visita.class)
                .setParameter("importeAlto", importe)
                .getResultList();
    }

    @Override
    public Visita guardar(Visita p) {
        return sessionFactory.getCurrentSession().merge(p);
    }


    @Override
    public void eliminar(Integer id) {
        var session = sessionFactory.getCurrentSession();
        Visita p = session.find(Visita.class, id);
        if (p != null) {
            session.remove(p);
        }
    }

    @Override
    public Optional<Visita> buscarPorId(Integer id) {

        return Optional.ofNullable(
                sessionFactory.getCurrentSession().find(Visita.class, id));

    }

    @Override
    public List<Visita> buscarTodos() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Visita", Visita.class)
                .getResultList();

    }

    @Override
    public List<Visita> buscarPorMascota(Integer id) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Visita e WHERE e.mascota.id = :mascotaId", Visita.class)
                .setParameter("mascotaId", id)
                .getResultList();
    }
}
