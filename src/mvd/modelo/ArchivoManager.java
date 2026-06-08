package mvd.modelo;

import java.io.*;
import java.util.ArrayList;

public class ArchivoManager {
    private static final String NOMBRE_ARCHIVO = "compras_parque.txt";

    public void guardarCompra(String lineaCompra) throws IOException {
        FileWriter fw = null;
        BufferedWriter bw = null;
        PrintWriter out = null;

        try {
            fw = new FileWriter(NOMBRE_ARCHIVO, true);
            bw = new BufferedWriter(fw);
            out = new PrintWriter(bw);
            out.println(lineaCompra);
        } finally {
            try {
                if (out != null) out.close();
                if (bw != null) bw.close();
                if (fw != null) fw.close();
                System.out.println("Archivo cerrado correctamente.");
            } catch (IOException e) {
                System.err.println("Error al cerrar el archivo: " + e.getMessage());
            }
        }
    }

    public String leerHistorial() throws IOException {
        File archivo = new File(NOMBRE_ARCHIVO);
        if (!archivo.exists()) {
            throw new FileNotFoundException("El archivo aún no ha sido creado.");
        }

        StringBuilder contenido = new StringBuilder();
        BufferedReader br = null;

        try {
            br = new BufferedReader(new FileReader(archivo));
            String linea;
            while ((linea = br.readLine()) != null) {
                contenido.append(linea).append("\n");
            }
        } finally {
            try {
                if (br != null) {
                    br.close();
                    System.out.println("Archivo de lectura cerrado correctamente.");
                }
            } catch (IOException e) {
                System.err.println("Error al cerrar el archivo: " + e.getMessage());
            }
        }
        return contenido.toString();
    }

    public String buscarPorCliente(String nombreBusqueda) {
        if (nombreBusqueda == null || nombreBusqueda.trim().isEmpty()) {
            return "El nombre no puede estar vacío.";
        }

        StringBuilder resultados = new StringBuilder();
        BufferedReader br = null;

        try {
            File archivo = new File(NOMBRE_ARCHIVO);
            if (!archivo.exists()) {
                return "No existen compras registradas aún.";
            }

            br = new BufferedReader(new FileReader(archivo));
            String linea;
            boolean encontrado = false;

            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split(" \\| ");
                if (partes.length > 0 && partes[0].trim().equalsIgnoreCase(nombreBusqueda.trim())) {
                    resultados.append(linea).append("\n");
                    encontrado = true;
                }
            }

            return encontrado ? resultados.toString() : "No se encontraron compras para: " + nombreBusqueda;

        } catch (IOException e) {
            return "Error al leer el archivo: " + e.getMessage();
        } finally {
            try {
                if (br != null) {
                    br.close();
                    System.out.println("Búsqueda finalizada, archivo cerrado.");
                }
            } catch (IOException ex) {
                System.err.println("Error al cerrar el archivo: " + ex.getMessage());
            }
        }
    }
}