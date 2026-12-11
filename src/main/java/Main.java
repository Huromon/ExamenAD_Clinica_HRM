import services.FicheroService;

import java.time.LocalDate;

public class Main {
    static void main() {
        FicheroService ficheroService = new FicheroService();

        ficheroService.leerMascotasJson();
        System.out.println(ficheroService.getMascotas().stream().toList());
        System.out.println(ficheroService.getVisitas().stream().toList());

        ficheroService.generarTxtVisitasDia(LocalDate.now());



    }
}
