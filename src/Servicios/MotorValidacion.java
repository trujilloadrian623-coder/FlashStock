package Servicios;

import Estructuras.TADColaProceso;
import Estructuras.TADListaProductos;
import Modelos.Producto;
import Modelos.SolicitudCompra;

import java.util.List;
import java.util.ArrayList;

public class MotorValidacion {

    public List<SolicitudCompra> procesarCola(
            TADColaProceso<SolicitudCompra> cola,
            TADListaProductos catalogo
    ) {
        List<SolicitudCompra> procesadas = new ArrayList<>();

        while (!cola.isEmpty()) {
            SolicitudCompra solicitud = cola.desencolar();

            if (solicitud == null) {
                break;
            }

            Producto producto =
                    catalogo.buscarPorId(solicitud.getIdProducto());

            if (producto != null && producto.decrementarStock()) {
                solicitud.setEstado("Exitosa");
            } else {
                solicitud.setEstado("Rechazada por falta de stock");
            }

            procesadas.add(solicitud);
        }

        return procesadas;
    }
}