package Modelos;

public class ResultadoCompra {

    private boolean exitosa;
    private String mensaje;
    private SolicitudCompra solicitud;

    public ResultadoCompra(boolean exitosa, String mensaje, SolicitudCompra solicitud) {
        this.exitosa = exitosa;
        this.mensaje = mensaje;
        this.solicitud = solicitud;
    }

    public String toJson() {
        return "{"
                + "\"exitosa\":" + exitosa + ","
                + "\"mensaje\":\"" + mensaje + "\","
                + "\"usuario\":" + solicitud.getIdUsuario() + ","
                + "\"producto\":\"" + solicitud.getIdProducto() + "\","
                + "\"estado\":\"" + solicitud.getEstado() + "\""
                + "}";
    }

}
