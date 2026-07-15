package Algoritmos;

import java.util.Comparator;
import java.util.List;

// Algoritmo QuickSort recursivo implementado manualmente
// Profundidad O(log n), evita StackOverflow incluso con 100,000 elementos
public class Sorting {

    public static <T> void quickSort(List<T> lista, Comparator<T> comparador) {
        if (lista == null || lista.size() <= 1) return;
        quickSortRecursivo(lista, 0, lista.size() - 1, comparador);
    }

    private static <T> void quickSortRecursivo(List<T> lista, int low, int high, Comparator<T> comp) {
        if (low < high) {
            int pivotIndex = partition(lista, low, high, comp);
            quickSortRecursivo(lista, low, pivotIndex - 1, comp);
            quickSortRecursivo(lista, pivotIndex + 1, high, comp);
        }
    }

    private static <T> int partition(List<T> lista, int low, int high, Comparator<T> comp) {
        T pivot = lista.get(high);
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (comp.compare(lista.get(j), pivot) <= 0) {
                i++;
                swap(lista, i, j);
            }
        }
        swap(lista, i + 1, high);
        return i + 1;
    }

    private static <T> void swap(List<T> lista, int i, int j) {
        T temp = lista.get(i);
        lista.set(i, lista.get(j));
        lista.set(j, temp);
    }
}