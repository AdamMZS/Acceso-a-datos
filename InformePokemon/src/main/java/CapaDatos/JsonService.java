package CapaDatos;

import java.io.*;
import java.util.ArrayList;

public class JsonService {

    private String ruta = "pokemon.json";

    public JsonService() {
    }

    public JsonService(String ruta) {
        this.ruta = ruta;
    }

    public String AlmacenarDatos() {
        StringBuilder contenido = new StringBuilder();

        try (FileReader fr = new FileReader(ruta);
             BufferedReader br = new BufferedReader(fr)) {

            String linea;
            while ((linea = br.readLine()) != null) {
                contenido.append(linea).append("\n");
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException("No se encontró el archivo: " + ruta, e);
        } catch (IOException e) {
            throw new RuntimeException("Error leyendo el archivo", e);
        }

        return contenido.toString();
    }

    public void escribirDatos(String texto) {
        try (FileWriter fw = new FileWriter("informe_pokemon.txt");
             BufferedWriter bw = new BufferedWriter(fw)) {

            bw.write(texto);

        } catch (IOException e) {
            throw new RuntimeException("Error escribiendo informe_pokemon.txt", e);
        }
    }
    public ArrayList<Pokemon> obtenerPokemon() {
        String json = AlmacenarDatos();
        ArrayList<Pokemon> lista = new ArrayList<>();

        json = json.trim();

        if (json.length() < 2 ||
                !json.startsWith("[") ||
                !json.endsWith("]")) {
            throw new RuntimeException("El JSON no contiene un array válido");
        }

        json = json.substring(1, json.length() - 1).trim();

        if (json.isEmpty()) {
            return lista;
        }

        String[] objetos = json.split("\\},\\s*\\{");

        for (String objeto : objetos) {
            objeto = objeto.replace("{", "").replace("}", "");

            int id = 0;
            String nombre = "";
            String tipo = "";
            int nivel = 0;
            int ps = 0;

            String[] campos = objeto.split(",");

            for (String campo : campos) {
                String[] partes = campo.split(":", 2);

                if (partes.length < 2) {
                    continue;
                }

                String clave = partes[0].trim().replace("\"", "");
                String valor = partes[1].trim().replace("\"", "");

                switch (clave) {
                    case "id":
                        id = Integer.parseInt(valor);
                        break;
                    case "nombre":
                        nombre = valor;
                        break;
                    case "tipo":
                        tipo = valor;
                        break;
                    case "nivel":
                        nivel = Integer.parseInt(valor);
                        break;
                    case "ps":
                        ps = Integer.parseInt(valor);
                        break;
                }
            }

            lista.add(new Pokemon(id, nombre, tipo, nivel, ps));
        }

        return lista;
    }


}