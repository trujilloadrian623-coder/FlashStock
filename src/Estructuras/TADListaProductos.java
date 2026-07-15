package Estructuras;

import Modelos.Producto;
public class TADListaProductos {

    private Nodo<Producto> cabeza;
    private int size;

    public TADListaProductos() {
        cabeza = null;
        size = 0;
    }

    public void agregar(Producto producto) {
        Nodo<Producto> nuevo = new Nodo<>(producto);

        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            Nodo<Producto> actual = cabeza;

            while (actual.getSiguiente() != null) {
                actual = actual.getSiguiente();
            }

            actual.setSiguiente(nuevo);
        }

        size++;
    }

    public Producto buscarPorId(String id) {
        Nodo<Producto> actual = cabeza;

        while (actual != null) {
            if (actual.getDato().getId().equals(id)) {
                return actual.getDato();
            }

            actual = actual.getSiguiente();
        }

        return null;
    }

    public Producto obtener(int indice) {
        if (indice < 0 || indice >= size) {
            return null;
        }

        Nodo<Producto> actual = cabeza;

        for (int i = 0; i < indice; i++) {
            actual = actual.getSiguiente();
        }

        return actual.getDato();
    }

    public void limpiar() {
        cabeza = null;
        size = 0;
    }

    public int tamano() {
        return size;
    }

    public boolean estaVacia() {
        return cabeza == null;
    }

    public Nodo<Producto> getCabeza() {
        return cabeza;
    }

}
