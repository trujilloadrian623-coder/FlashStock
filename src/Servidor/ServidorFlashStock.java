package Servidor;

import Controlador.ControladorFlashStock;
import Modelos.ResultadoCompra;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ServidorFlashStock {

    private static ControladorFlashStock controlador = new ControladorFlashStock();

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", exchange -> servirArchivo(exchange, "web/login.html", "text/html"));
        server.createContext("/login.css", exchange -> servirArchivo(exchange, "web/login.css", "text/css"));
        server.createContext("/login.js", exchange -> servirArchivo(exchange, "web/login.js", "application/javascript"));

        server.createContext("/admin.html", exchange -> servirArchivo(exchange, "web/admin.html", "text/html"));
        server.createContext("/style.css", exchange -> servirArchivo(exchange, "web/style.css", "text/css"));
        server.createContext("/script.js", exchange -> servirArchivo(exchange, "web/script.js", "application/javascript"));

        server.createContext("/usuario.html", exchange -> servirArchivo(exchange, "web/usuario.html", "text/html"));
        server.createContext("/usuario.css", exchange -> servirArchivo(exchange, "web/usuario.css", "text/css"));
        server.createContext("/usuario.js", exchange -> servirArchivo(exchange, "web/usuario.js", "application/javascript"));

        server.createContext("/img/flashstock_home.png",
                exchange -> servirArchivo(exchange, "web/img/flashstock_home.png", "image/png"));

        server.createContext("/img/productos", exchange -> {
            String ruta = exchange.getRequestURI().getPath();
            String nombreArchivo = ruta.replace("/img/productos/", "");

            servirArchivo(exchange, "web/img/productos/" + nombreArchivo, "image/png");
        });

        server.createContext("/api/abrir-evento", exchange -> {
            controlador.abrirEvento();
            responder(exchange, "{\"mensaje\":\"Evento abierto correctamente\"}");
        });

        server.createContext("/api/inventario", exchange -> {
            responder(exchange, controlador.mostrarInventarioJson());
        });

        server.createContext("/api/simular", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            int num = 100;

            if (query != null && query.startsWith("num=")) {
                num = Integer.parseInt(query.replace("num=", ""));
            }

            String reporte = controlador.simularYProcesar(num);

            responder(exchange, "{\"reporte\":\"" + escaparJson(reporte) + "\"}");
        });

        server.createContext("/api/reporte", exchange -> {
            try {
                String contenido = Files.readString(Paths.get("historial_transacciones.txt"));
                responder(exchange, "{\"reporte\":\"" + escaparJson(contenido) + "\"}");
            } catch (Exception e) {
                responder(exchange, "{\"reporte\":\"No existe reporte todavía.\"}");
            }
        });

        server.createContext("/api/comprar", exchange -> {
            String query = exchange.getRequestURI().getQuery();

            int usuario = 0;
            String producto = "";

            if (query != null) {
                String[] parametros = query.split("&");

                for (String parametro : parametros) {
                    String[] partes = parametro.split("=");

                    if (partes.length == 2) {
                        if (partes[0].equals("usuario")) {
                            usuario = Integer.parseInt(partes[1]);
                        }

                        if (partes[0].equals("producto")) {
                            producto = partes[1];
                        }
                    }
                }
            }

            ResultadoCompra resultado =
                    controlador.comprarProductoUsuario(usuario, producto);

            responder(exchange, resultado.toJson());
        });

        server.createContext("/api/compras-usuarios", exchange -> {
            responder(exchange, controlador.comprasUsuariosJson());
        });

        server.createContext("/api/login", exchange -> {
            String query = exchange.getRequestURI().getQuery();

            String correo = "";
            String password = "";
            String rol = "";

            if (query != null) {
                String[] parametros = query.split("&");

                for (String parametro : parametros) {
                    String[] partes = parametro.split("=");

                    if (partes.length == 2) {
                        if (partes[0].equals("correo")) correo = partes[1];
                        if (partes[0].equals("password")) password = partes[1];
                        if (partes[0].equals("rol")) rol = partes[1];
                    }
                }
            }

            boolean permitido = false;
            String mensaje;

            if (rol.equals("admin")) {
                permitido = correo.equals("admin@flashstock.com")
                        && password.equals("admin123");

                mensaje = permitido
                        ? "Administrador validado correctamente."
                        : "Credenciales de administrador incorrectas.";
            } else if (rol.equals("usuario")) {
                permitido = true;
                mensaje = "Usuario validado correctamente.";
            } else {
                mensaje = "Rol no válido.";
            }

            responder(exchange,
                    "{"
                            + "\"permitido\":" + permitido + ","
                            + "\"rol\":\"" + rol + "\","
                            + "\"mensaje\":\"" + mensaje + "\""
                            + "}");
        });

        server.createContext("/api/agregar-producto", exchange -> {
            String query = exchange.getRequestURI().getQuery();

            String id = "";
            String nombre = "";
            String categoria = "";
            int stock = 0;
            double precio = 0;

            if (query != null) {
                String[] parametros = query.split("&");

                for (String parametro : parametros) {
                    String[] partes = parametro.split("=");

                    if (partes.length == 2) {
                        if (partes[0].equals("id")) {
                            id = partes[1];
                        }

                        if (partes[0].equals("nombre")) {
                            nombre = URLDecoder.decode(partes[1], StandardCharsets.UTF_8);
                        }

                        if (partes[0].equals("stock")) {
                            stock = Integer.parseInt(partes[1]);
                        }

                        if (partes[0].equals("precio")) {
                            precio = Double.parseDouble(partes[1]);
                        }

                        if (partes[0].equals("categoria")) {
                            categoria = partes[1];
                        }
                    }
                }
            }

            responder(exchange,
                    controlador.agregarProductoDesdeAdmin(id, nombre, stock, precio, categoria));
        });

        server.createContext("/api/descuento-producto", exchange -> {
            String query = exchange.getRequestURI().getQuery();

            String id = "";
            double descuento = 0;

            if (query != null) {
                String[] parametros = query.split("&");

                for (String parametro : parametros) {
                    String[] partes = parametro.split("=");

                    if (partes.length == 2) {
                        if (partes[0].equals("id")) {
                            id = partes[1];
                        }

                        if (partes[0].equals("descuento")) {
                            descuento = Double.parseDouble(partes[1]);
                        }
                    }
                }
            }

            responder(exchange,
                    controlador.aplicarDescuentoProducto(id, descuento));
        });

        server.start();

        System.out.println("===================================");
        System.out.println("SERVIDOR FLASHSTOCK INICIADO");
        System.out.println("Login: http://localhost:8080");
        System.out.println("Administrador: http://localhost:8080/admin.html");
        System.out.println("Usuario: http://localhost:8080/usuario.html");
        System.out.println("===================================");
    }

    private static void servirArchivo(HttpExchange exchange,
                                      String ruta,
                                      String tipo) throws IOException {

        File archivo = new File(ruta);

        if (!archivo.exists()) {
            responder(exchange, "Archivo no encontrado.");
            return;
        }

        byte[] contenido = Files.readAllBytes(archivo.toPath());

        exchange.getResponseHeaders()
                .set("Content-Type", tipo + "; charset=UTF-8");

        exchange.sendResponseHeaders(200, contenido.length);

        OutputStream os = exchange.getResponseBody();
        os.write(contenido);
        os.close();
    }

    private static void responder(HttpExchange exchange,
                                  String respuesta) throws IOException {

        byte[] bytes = respuesta.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders()
                .set("Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(200, bytes.length);

        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static String escaparJson(String texto) {
        return texto
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }
}