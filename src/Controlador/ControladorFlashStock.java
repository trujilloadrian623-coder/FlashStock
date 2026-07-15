package Controlador;

import Modelos.Producto;
import Modelos.SolicitudCompra;
import Estructuras.TADColaProceso;
import Estructuras.TADListaProductos;
import Servicios.MotorValidacion;
import Servicios.ReporteEstadistico;
import Algoritmos.Search;
import Modelos.ResultadoCompra;
import Servicios.PersistenciaProductos;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.ArrayList;

public class ControladorFlashStock {

    private TADListaProductos catalogo;
    private boolean eventoActivo;
    private TADColaProceso<SolicitudCompra> colaPeticiones;
    private List<SolicitudCompra> comprasUsuarios;

    public ControladorFlashStock() {
        catalogo = new TADListaProductos();

        if (PersistenciaProductos.existeArchivo()) {
            PersistenciaProductos.cargarProductos(catalogo);
        } else {
            cargarCatalogoInicial();
            PersistenciaProductos.guardarProductos(catalogo);
        }

        eventoActivo = false;
        colaPeticiones = new TADColaProceso<>();
        comprasUsuarios = new ArrayList<>();
    }

    private void cargarCatalogoInicial() {
        catalogo.limpiar();

        catalogo.agregar(new Producto("P001", "Laptop EPN Pro", 3, 999, "Laptops"));
        catalogo.agregar(new Producto("P002", "Mouse Gaming RGB", 5, 25, "Perifericos"));
        catalogo.agregar(new Producto("P003", "Teclado Mecánico", 7, 85, "Perifericos"));
        catalogo.agregar(new Producto("P004", "Monitor Gamer 24 pulgadas", 4, 240, "Perifericos"));
        catalogo.agregar(new Producto("P005", "Auriculares Bluetooth", 6, 70, "Perifericos"));
        catalogo.agregar(new Producto("P006", "Smartwatch", 8, 150, "Wearables"));
        catalogo.agregar(new Producto("P007", "Disco SSD", 10, 120, "Componentes"));
        catalogo.agregar(new Producto("P008", "Memoria RAM 16GB", 9, 95, "Componentes"));
        catalogo.agregar(new Producto("P009", "Webcam HD", 5, 55, "Perifericos"));
        catalogo.agregar(new Producto("P010", "Laptop Gamer RTX", 2, 1800, "Laptops"));
    }

    public TADListaProductos getCatalogo() {
        return catalogo;
    }

    public void abrirEvento() {
            eventoActivo = true;
            colaPeticiones = new TADColaProceso<>();
    }

    public void cerrarEvento() {
        eventoActivo = false;
    }

    public boolean isEventoActivo() {
        return eventoActivo;
    }

    public String mostrarInventario() {
        StringBuilder sb = new StringBuilder("--- Catálogo de productos ---\n");

        for (int i = 0; i < catalogo.tamano(); i++) {
            Producto p = catalogo.obtener(i);
            sb.append(p).append("\n");
        }

        return sb.toString();
    }

    public String mostrarInventarioJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");

        for (int i = 0; i < catalogo.tamano(); i++) {
            Producto p = catalogo.obtener(i);

            String estado = p.getStock() > 0 ? "Disponible" : "Agotado";

            sb.append("{");
            sb.append("\"id\":\"").append(p.getId()).append("\",");
            sb.append("\"nombre\":\"").append(p.getNombre()).append("\",");
            sb.append("\"categoria\":\"").append(p.getCategoria()).append("\",");
            sb.append("\"stock\":").append(p.getStock()).append(",");
            sb.append("\"precio\":").append(p.getPrecio()).append(",");
            sb.append("\"descuento\":").append(p.getDescuento()).append(",");
            sb.append("\"precioFinal\":").append(p.getPrecioFinal()).append(",");
            sb.append("\"estado\":\"").append(estado).append("\"");
            sb.append("}");

            if (i < catalogo.tamano() - 1) {
                sb.append(",");
            }
        }

        sb.append("]");
        return sb.toString();
    }

    public String simularYProcesar(int numSolicitudes) {

        if (!eventoActivo) {
            return "Evento cerrado. Abra el evento primero.";
        }

        if (numSolicitudes <= 0) {
            return "Número de solicitudes inválido.";
        }

        long inicio = System.currentTimeMillis();

        int hilosMax = Math.min(
                100,
                Runtime.getRuntime().availableProcessors() * 2
        );

        ExecutorService executor = Executors.newFixedThreadPool(hilosMax);
        CountDownLatch latch = new CountDownLatch(numSolicitudes);
        Random rand = new Random();

        for (int i = 0; i < numSolicitudes; i++) {
            executor.submit(() -> {
                int idUsuario = rand.nextInt(1000) + 1;

                Producto productoAleatorio =
                        catalogo.obtener(rand.nextInt(catalogo.tamano()));

                String idProducto = productoAleatorio.getId();

                long timestamp = System.currentTimeMillis();

                SolicitudCompra solicitud = new SolicitudCompra(
                        idUsuario,
                        idProducto,
                        timestamp
                );

                colaPeticiones.encolar(solicitud);
                latch.countDown();
            });
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        executor.shutdown();

        MotorValidacion motor = new MotorValidacion();

        List<SolicitudCompra> procesadas =
                motor.procesarCola(colaPeticiones, catalogo);

        long fin = System.currentTimeMillis();
        long tiempoTotal = fin - inicio;

        Runtime runtime = Runtime.getRuntime();
        runtime.gc();

        long memoriaUsada =
                runtime.totalMemory() - runtime.freeMemory();

        String reporte = ReporteEstadistico.generarReporteTexto(
                procesadas,
                tiempoTotal,
                memoriaUsada
        );

        eventoActivo = false;

        return reporte;
    }

    public String buscarProducto(String id) {
        Producto encontrado = Search.buscarProductoRecursivo(catalogo, id, 0);

        if (encontrado != null) {
            return "Producto encontrado: " + encontrado;
        } else {
            return "Producto no existe.";
        }
    }

    public ResultadoCompra comprarProductoUsuario(int idUsuario, String idProducto) {

        SolicitudCompra solicitud = new SolicitudCompra(
                idUsuario,
                idProducto,
                System.currentTimeMillis()
        );

        if (!eventoActivo) {
            solicitud.setEstado("Rechazada: evento cerrado");

            return new ResultadoCompra(
                    false,
                    "El evento está cerrado. No se puede realizar la compra.",
                    solicitud
            );
        }

        Producto producto = catalogo.buscarPorId(idProducto);

        if (producto == null) {
            solicitud.setEstado("Rechazada: producto no existe");

            return new ResultadoCompra(
                    false,
                    "El producto seleccionado no existe.",
                    solicitud
            );
        }

        colaPeticiones.encolar(solicitud);

        MotorValidacion motor = new MotorValidacion();

        List<SolicitudCompra> procesadas =
                motor.procesarCola(colaPeticiones, catalogo);

        SolicitudCompra procesada =
                procesadas.get(procesadas.size() - 1);

        boolean exitosa =
                procesada.getEstado().equals("Exitosa");

        if (exitosa) {
            comprasUsuarios.add(procesada);
        }

        String mensaje = exitosa
                ? "Compra realizada correctamente."
                : "Compra rechazada por falta de stock.";

        return new ResultadoCompra(exitosa, mensaje, procesada);
    }

    public String comprasUsuariosJson() {

        StringBuilder sb = new StringBuilder();
        sb.append("[");

        for (int i = 0; i < comprasUsuarios.size(); i++) {

            SolicitudCompra s = comprasUsuarios.get(i);

            sb.append("{");
            sb.append("\"usuario\":").append(s.getIdUsuario()).append(",");
            sb.append("\"producto\":\"").append(s.getIdProducto()).append("\",");
            sb.append("\"estado\":\"").append(s.getEstado()).append("\",");
            sb.append("\"time\":").append(s.getTimestamp());
            sb.append("}");

            if (i < comprasUsuarios.size() - 1) {
                sb.append(",");
            }
        }

        sb.append("]");

        return sb.toString();
    }
    public String agregarProductoDesdeAdmin(
            String id,
            String nombre,
            int stock,
            double precio,
            String categoria) {

        if (id == null || id.isBlank()
                || nombre == null || nombre.isBlank()
                || categoria == null || categoria.isBlank()) {

            return "{\"mensaje\":\"Debe completar todos los campos.\"}";
        }

        if (stock < 0 || precio < 0) {
            return "{\"mensaje\":\"El stock y el precio no pueden ser negativos.\"}";
        }

        Producto existente = catalogo.buscarPorId(id);

        if (existente != null) {
            return "{\"mensaje\":\"Ya existe un producto con ese ID.\"}";
        }

        Producto nuevo = new Producto(
                id,
                nombre,
                stock,
                precio,
                categoria
        );

        catalogo.agregar(nuevo);

        // Guarda inmediatamente todo el catálogo.
        PersistenciaProductos.guardarProductos(catalogo);

        return "{\"mensaje\":\"Producto agregado y guardado correctamente.\"}";
    }
    public String aplicarDescuentoProducto(String idProducto, double descuento) {

        Producto producto = catalogo.buscarPorId(idProducto);

        if (producto == null) {
            return "{\"mensaje\":\"Producto no encontrado.\"}";
        }

        producto.setDescuento(descuento);

        return "{\"mensaje\":\"Descuento aplicado correctamente.\"}";
    }
}