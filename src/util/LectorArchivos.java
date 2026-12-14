package util;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import modelo.Arista;
import modelo.Nodo;

/** Lee los nodos y las rutas desde los archivos CSV del proyecto. */
public class LectorArchivos {

    /** Lee las filas de nodos e ignora la fila de encabezados del CSV. */
    public static List<Nodo> leerNodos(String rutaArchivo) throws IOException {
        List<Nodo> listaNodos = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            boolean esPrimeraLinea = true;

            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) {
                    continue;
                }
                if (esPrimeraLinea) {
                    esPrimeraLinea = false;
                    continue;
                }

                String[] partes = linea.split(",");
                if (partes.length >= 3) {
                    String id = partes[0].trim();
                    String nombre = partes[1].trim();
                    String tipo = partes[2].trim();
                    listaNodos.add(new Nodo(id, nombre, tipo));
                }
            }
        }

        return listaNodos;
    }

    /** Lee rutas, costos, capacidades y estados desde un archivo CSV. */
    public static List<Arista> leerAristas(String rutaArchivo) throws IOException {
        List<Arista> listaAristas = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            boolean esPrimeraLinea = true;

            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) {
                    continue;
                }
                if (esPrimeraLinea) {
                    esPrimeraLinea = false;
                    continue;
                }

                String[] partes = linea.split(",");
                if (partes.length >= 5) {
                    String origen = partes[0].trim();
                    String destino = partes[1].trim();
                    double costoDistancia = Double.parseDouble(partes[2].trim());
                    double capacidadMax = Double.parseDouble(partes[3].trim());
                    boolean activa = Boolean.parseBoolean(partes[4].trim());
                    listaAristas.add(new Arista(origen, destino, costoDistancia, capacidadMax, activa));
                }
            }
        }

        return listaAristas;
    }
}
