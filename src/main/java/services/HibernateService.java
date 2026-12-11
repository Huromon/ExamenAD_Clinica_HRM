package services;

import models.Mascota;
import models.Visita;
import org.hibernate.SessionFactory;
import repositories.RepositorioMascota;
import repositories.RepositorioVisita;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class HibernateService {
    private RepositorioMascota mascotarepositorio;
    private RepositorioVisita visitaRepositorio;
    private SessionFactory sessionFactory;
    public HibernateService(SessionFactory sessionFactory , RepositorioMascota repositorioMascota , RepositorioVisita repositorioVisita){
        this.mascotarepositorio =repositorioMascota;
        this.visitaRepositorio = repositorioVisita;
        this.sessionFactory = sessionFactory;
    }


    public String buscarFichaCompleta(Integer id){
        var session = sessionFactory.getCurrentSession();
        var tx = session.beginTransaction();
        try {
            String resultado = "";
            Optional<Mascota> mascota = mascotarepositorio.buscarPorId(id);
            if(mascota.isPresent()){
                resultado = "Cliente:\n[" + mascota.get().getNombre_dueno() + " | "+ mascota.get().getTelefono_dueno() + " ]";
                resultado = "\nMascota:\n[" + mascota.get().getNombre() + " | "+ mascota.get().getEspecie() + " | " + mascota.get().getFecha_nacimiento()+ " ]";
                Optional<List<Visita>> pagoo = Optional.ofNullable(visitaRepositorio.buscarPorMascota(id));
                if(!pagoo.get().isEmpty()){
                    resultado += "\nPagos:";
                    for(Visita p : pagoo.get()){
                        resultado +=
                                "\n[ " +
                                        p.getMotivo() +
                                        " | " +
                                        p.getImporte() +
                                        " | "  +
                                        p.getFecha().toString() + " ]";
                    }
                }else{
                    resultado += "\nNo se han realizado ninguna visita";
                }
            }else{
                resultado = "No existe en la tabla la mascota indicado";
            }
            tx.commit();
            return resultado;
        } catch (RuntimeException e) {
            tx.rollback();
            throw e;
        }


    }

    public String moverVisita(Integer id_de_Visita , Integer id_Mascota_destino){
        var session = sessionFactory.getCurrentSession();
        var tx = session.beginTransaction();
        String resultado = "";
        try {
            if (!visitaRepositorio.buscarPorId(id_de_Visita).isEmpty()){
                Visita pagoo = visitaRepositorio.buscarPorId(id_de_Visita).get();
                if(!mascotarepositorio.buscarPorId(id_Mascota_destino).isEmpty()){
                    Mascota Socio = mascotarepositorio.buscarPorId(id_Mascota_destino).get();
                    pagoo.setMascota(Socio);
                    resultado = "se ha movido el pago a la mascota:" + Socio.getNombre();
                }else{
                    tx.rollback();
                    resultado = "no existe la mascota indicada";
                }

            }else{
                tx.rollback();
                resultado = "no existe la Visita indicada";
            }


            tx.commit();
        } catch (RuntimeException e) {
            tx.rollback();
            resultado += "- no se ha podido realizar la operacion";

        }
        return resultado;
    }

    public String  visitaCaras(BigDecimal importe){
        var session = sessionFactory.getCurrentSession();
        var tx = session.beginTransaction();
        String Resultado = "";
        try{
            List<Visita> pagos = visitaRepositorio.visitaCara(importe);
            if(!pagos.isEmpty()){
                for(Visita g :pagos){

                    Resultado +=
                            "\n[ " + g.getFecha().toString() + " ]=[ motivo: " + g.getMotivo() + " | importe: " + g.getImporte() + " | mascota: " +  g.getMascota().getNombre()
                                    + " | dueño: " +  g.getMascota().getNombre_dueno()+ " ]";
                }
            }
            tx.commit();
            return Resultado;
        } catch (RuntimeException e) {
            tx.rollback();
            throw e;
        }

    }

}
