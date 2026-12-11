

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import repositories.RepositorioMascota;
import repositories.RepositorioVisita;
import services.HibernateService;

import java.math.BigDecimal;

public class Main3 {
    static void main  () {
        var cfg = new Configuration().configure();
        SessionFactory sf = cfg.buildSessionFactory();
        RepositorioMascota repositorioMascota = new RepositorioMascota(sf);
        RepositorioVisita repositorioVisita = new RepositorioVisita(sf);
        HibernateService hibernateService = new HibernateService(sf, repositorioMascota,repositorioVisita);


        String Resultado="";
        Resultado = hibernateService.buscarFichaCompleta(1);
        System.out.println(Resultado);
        Resultado = hibernateService.visitaCaras(BigDecimal.valueOf(1000));
        System.out.println(Resultado);
        Resultado= hibernateService.moverVisita(1,2);
        System.out.println(Resultado);

    }
}
