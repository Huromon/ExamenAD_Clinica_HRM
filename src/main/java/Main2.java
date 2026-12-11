import data.DataSourceFactory;
import data.MascotaJdbcDAO;
import data.VisitaJdbcDAO;
import models.Visita;
import services.FicheroService;
import services.JdbcService;

import javax.sql.DataSource;

public class Main2 {

    static void main() {

     DataSource ds =  DataSourceFactory.getDataSource();
     JdbcService jdbcService = new JdbcService(ds);
     jdbcService.importarMascotasJson();
        System.out.println(   jdbcService.obtenerImporteTotalPorMascota().stream().toList());


    }


}
