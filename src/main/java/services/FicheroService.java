package services;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import models.Mascota;
import models.Visita;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class FicheroService {


    private static final String RUTA_MASCOTAS = "/mascotas.json";


    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("yyyy-MM-dd");


    private final List<Mascota> mascotas = new ArrayList<>();


    private final List<Visita> visitas = new ArrayList<>();


    public void leerMascotasJson() {
        mascotas.clear();
        visitas.clear();

        try (InputStream inputStream = FicheroService.class.getResourceAsStream(RUTA_MASCOTAS)) {
            if (inputStream == null) {
                throw new IllegalStateException("No se ha encontrado el fichero " + RUTA_MASCOTAS);
            }
            try (Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                JsonArray array = JsonParser.parseReader(reader).getAsJsonArray();

                for (JsonElement elemento : array) {
                    JsonObject objeto = elemento.getAsJsonObject();

                    Mascota mascota = new Mascota();
                    mascota.setId(objeto.get("id").getAsInt());
                    mascota.setNombre(texto(objeto, "nombre"));
                    mascota.setEspecie(texto(objeto, "especie"));
                    mascota.setFecha_nacimiento(fecha(objeto, "fechaNacimiento"));
                    mascota.setNombre_dueno(texto(objeto, "nombreDueno"));
                    mascota.setTelefono_dueno(texto(objeto, "telefonoDueno"));
                    mascota.setUltima_visita(fecha(objeto, "ultimaVisita"));
                    mascotas.add(mascota);

                    JsonArray visitasJson = objeto.getAsJsonArray("visitas");
                    if (visitasJson == null) {
                        continue;
                    }
                    for (JsonElement elementoVisita : visitasJson) {
                        JsonObject objetoVisita = elementoVisita.getAsJsonObject();

                        Visita visita = new Visita();
                        visita.setId(objetoVisita.get("id").getAsInt());
                        visita.setFecha(fecha(objetoVisita, "fecha"));
                        visita.setMotivo(texto(objetoVisita, "motivo"));
                        visita.setImporte(decimal(objetoVisita, "importe"));
                        visita.setMascota(mascota);

                        visitas.add(visita);
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Error al leer el fichero " + RUTA_MASCOTAS, e);
        }
    }


    public List<Mascota> getMascotas() {
        return Collections.unmodifiableList(mascotas);
    }


    public List<Visita> getVisitas() {
        return Collections.unmodifiableList(visitas);
    }


    public Path generarTxtVisitasDia(Date dia) {
        if (dia == null) {
            throw new IllegalArgumentException("El día no puede ser nulo");
        }
        return generarTxtVisitasDia(dia.toLocalDate());
    }


    public Path generarTxtVisitasDia(LocalDate dia) {
        if (dia == null) {
            throw new IllegalArgumentException("El día no puede ser nulo");
        }

        if (mascotas.isEmpty() && visitas.isEmpty()) {
            leerMascotasJson();
        }

        List<Visita> visitasDelDia = visitas.stream()
                .filter(visita -> visita.getFecha() != null)
                .filter(visita -> visita.getFecha().toLocalDate().equals(dia))
                .sorted(Comparator.comparingInt(Visita::getId))
                .toList();

        Path archivo = Path.of("visitas_" + dia.format(FORMATO_DIA) + ".txt");

        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write("INFORME DE VISITAS DEL DÍA " + dia.format(FORMATO_DIA));
            writer.newLine();
            writer.newLine();

            if (visitasDelDia.isEmpty()) {
                writer.write("No hay visitas registradas para el día " + dia.format(FORMATO_DIA) + ".");
                writer.newLine();
            } else {
                writer.write("Total de visitas: " + visitasDelDia.size());
                writer.newLine();
                writer.newLine();

                for (Visita visita : visitasDelDia) {
                    writer.write("Visita " + visita.getId()
                            + " | Mascota: " + nombreMascota(visita)
                            + " | Motivo: " + (visita.getMotivo() != null ? visita.getMotivo() : "-")
                            + " | Importe: " + (visita.getImporte() != null
                                    ? visita.getImporte().toPlainString() + " €"
                                    : "-"));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Error al generar el fichero " + archivo, e);
        }

        return archivo;
    }

    private static String nombreMascota(Visita visita) {
        if (visita.getMascota() == null) {
            return "Sin mascota";
        }
        if (visita.getMascota().getNombre() != null) {
            return visita.getMascota().getNombre();
        }
        return "Mascota #" + visita.getMascota().getId();
    }

    private static String texto(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);
        return valor == null || valor.isJsonNull() ? null : valor.getAsString();
    }

    private static Date fecha(JsonObject objeto, String campo) {
        String valor = texto(objeto, campo);
        return valor == null || valor.isBlank() ? null : Date.valueOf(valor);
    }

    private static BigDecimal decimal(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);
        return valor == null || valor.isJsonNull() ? null : valor.getAsBigDecimal();
    }




}
