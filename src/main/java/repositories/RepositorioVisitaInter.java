package repositories;

import models.Visita;

public interface RepositorioVisitaInter extends Repositorio<Visita>{
    Object buscarPorMascota(Integer id);
}
