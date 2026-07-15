package Modelos;

public class SolicitudCompra {
    private int idUsuario;
    private String idProducto;
    private long timestamp;
    private String estado; // "Pendiente", "Exitosa", "Rechazada"

    public SolicitudCompra(int idUsuario, String idProducto, long timestamp) {
        this.idUsuario = idUsuario;
        this.idProducto = idProducto;
        this.timestamp = timestamp;
        this.estado = "Pendiente";
    }

    public int getIdUsuario() { return idUsuario; }
    public String getIdProducto() { return idProducto; }
    public long getTimestamp() { return timestamp; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return String.format("Usr:%d | Prod:%s | Time:%d | Estado:%s",
                idUsuario, idProducto, timestamp, estado);
    }
}