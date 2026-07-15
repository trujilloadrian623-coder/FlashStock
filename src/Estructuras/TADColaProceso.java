package Estructuras;

public class TADColaProceso<T> {
    private Nodo<T> frente;
    private Nodo<T> fin;
    private int size;

    public TADColaProceso() {
        frente = null;
        fin = null;
        size = 0;
    }

    public synchronized void encolar(T elemento) {
        Nodo<T> nuevo = new Nodo<>(elemento);
        if (isEmpty()) {
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.setSiguiente(nuevo);
            fin = nuevo;
        }
        size++;
    }

    public synchronized T desencolar() {
        if (isEmpty()) return null;
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) fin = null;
        size--;
        return dato;
    }

    public boolean isEmpty() { return frente == null; }
    public int size() { return size; }
}