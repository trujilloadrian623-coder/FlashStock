package Algoritmos;

import Estructuras.TADListaProductos;
import Modelos.Producto;

public class Search {

    public static Producto buscarProductoRecursivo(
            TADListaProductos productos,
            String id,
            int indice
    ) {
        if (indice >= productos.tamano()) {
            return null;
        }

        Producto actual = productos.obtener(indice);

        if (actual.getId().equals(id)) {
            return actual;
        }

        return buscarProductoRecursivo(productos, id, indice + 1);
    }
}