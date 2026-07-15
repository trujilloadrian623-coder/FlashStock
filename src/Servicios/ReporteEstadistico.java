package Servicios;

import Algoritmos.Sorting;
import Modelos.SolicitudCompra;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Comparator;
import java.util.List;

public class ReporteEstadistico {
    // Genera el reporte, ordena con QuickSort y guarda en archivo
    public static String generarReporteTexto(List<SolicitudCompra> solicitudes,
                                             long tiempoTotalMs, long memoriaUsadaBytes) {
        // Ordenamiento por timestamp usando QuickSort recursivo (seguro)
        Sorting.quickSort(solicitudes, Comparator.comparingLong(SolicitudCompra::getTimestamp));

        long aceptadas = solicitudes.stream().filter(s -> "Exitosa".equals(s.getEstado())).count();
        long rechazadas = solicitudes.size() - aceptadas;

        StringBuilder sb = new StringBuilder();
        sb.append("========== REPORTE FINAL ==========\n");
        sb.append("Total solicitudes: ").append(solicitudes.size()).append("\n");
        sb.append("Aceptadas (exitosas): ").append(aceptadas).append("\n");
        sb.append("Rechazadas (sin stock): ").append(rechazadas).append("\n");
        sb.append("Tiempo total ejecución (ms): ").append(tiempoTotalMs).append("\n");
        sb.append("Memoria utilizada (bytes): ").append(memoriaUsadaBytes).append("\n");
        sb.append("Memoria utilizada (KB): ").append(memoriaUsadaBytes / 1024).append("\n");
        sb.append("\n--- Detalle de transacciones (orden cronológico) ---\n");
        for (SolicitudCompra s : solicitudes) {
            sb.append(s).append("\n");
        }

        // Persistencia en archivo de texto
        try (PrintWriter out = new PrintWriter(new FileWriter("historial_transacciones.txt"))) {
            out.print(sb.toString());
            System.out.println("[INFO] Reporte guardado en historial_transacciones.txt");
        } catch (Exception e) {
            System.err.println("Error al guardar archivo: " + e.getMessage());
        }

        return sb.toString();
    }
}