package Servicios;

import Estructuras.Nodo;
import Estructuras.TADListaProductos;
import Modelos.Producto;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class PersistenciaProductos {

    private static final String ARCHIVO = "datos/productos.txt";

    public static boolean existeArchivo() {
        File archivo = new File(ARCHIVO);
        return archivo.exists() && archivo.length() > 0;
    }

    public static void guardarProductos(TADListaProductos catalogo) {
        File archivo = new File(ARCHIVO);
        File carpeta = archivo.getParentFile();

        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(archivo))) {

            Nodo<Producto> actual = catalogo.getCabeza();

            while (actual != null) {
                Producto p = actual.getDato();

                writer.write(
                        p.getId() + ";"
                                + p.getNombre() + ";"
                                + p.getStock() + ";"
                                + p.getPrecio() + ";"
                                + p.getCategoria() + ";"
                                + p.getDescuento()
                );

                writer.newLine();
                actual = actual.getSiguiente();
            }

            System.out.println(
                    "Productos guardados en: "
                            + archivo.getAbsolutePath()
            );

        } catch (IOException e) {
            System.out.println(
                    "Error al guardar productos: " + e.getMessage()
            );
        }
    }

    public static void cargarProductos(TADListaProductos catalogo) {
        File archivo = new File(ARCHIVO);

        if (!archivo.exists() || archivo.length() == 0) {
            return;
        }

        catalogo.limpiar();

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(archivo))) {

            String linea;

            while ((linea = reader.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }

                String[] datos = linea.split(";");

                if (datos.length < 6) {
                    System.out.println(
                            "Línea inválida en productos.txt: " + linea
                    );
                    continue;
                }

                Producto producto = new Producto(
                        datos[0],
                        datos[1],
                        Integer.parseInt(datos[2]),
                        Double.parseDouble(datos[3]),
                        datos[4]
                );

                producto.setDescuento(
                        Double.parseDouble(datos[5])
                );

                catalogo.agregar(producto);
            }

            System.out.println(
                    "Productos cargados desde: "
                            + archivo.getAbsolutePath()
            );

        } catch (Exception e) {
            System.out.println(
                    "Error al cargar productos: " + e.getMessage()
            );
        }
    }
}