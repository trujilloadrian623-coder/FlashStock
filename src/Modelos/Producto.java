package Modelos;

public class Producto {
    private final String id;
    private final String nombre;
    private final String categoria;
    private final double precio;
    private double descuento;
    private int stock;

    public Producto(String id, String nombre, int stockInicial, double precio, String categoria) {
        this.id = id;
        this.nombre = nombre;
        this.stock = stockInicial;
        this.precio = precio;
        this.categoria = categoria;
        this.descuento = 0;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public int getStock() { return stock; }
    public double getPrecio() { return precio; }
    public String getCategoria() { return categoria; }
    public double getDescuento() { return descuento; }

    public void setDescuento(double descuento) {
        if (descuento < 0) descuento = 0;
        if (descuento > 100) descuento = 100;
        this.descuento = descuento;
    }

    public double getPrecioFinal() {
        return precio - (precio * descuento / 100);
    }

    public synchronized boolean decrementarStock() {
        if (stock > 0) {
            stock--;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return id + " - " + nombre +
                " | Categoría: " + categoria +
                " | Precio: $" + precio +
                " | Descuento: " + descuento + "%" +
                " | Precio final: $" + getPrecioFinal() +
                " | Stock: " + stock;
    }
}