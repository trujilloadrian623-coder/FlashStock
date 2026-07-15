let carrito = [];
let productosGlobales = [];

document.addEventListener("DOMContentLoaded", () => {
    cargarInventario();
});

function mostrarProductosVista() {
    document.getElementById("vistaProductos").classList.remove("oculto");
    document.getElementById("vistaCarrito").classList.add("oculto");
}

function mostrarCarritoVista() {
    document.getElementById("vistaProductos").classList.add("oculto");
    document.getElementById("vistaCarrito").classList.remove("oculto");
    mostrarCarrito();
}

async function cargarInventario() {
    const lista = document.getElementById("listaProductos");
    lista.innerHTML = "Cargando productos...";

    try {
        const res = await fetch("/api/inventario");
        const productos = await res.json();

        productosGlobales = productos;
        mostrarProductos(productosGlobales);

    } catch (error) {
        lista.innerHTML = "Error al cargar productos.";
    }
}

function mostrarProductos(productos) {
    const lista = document.getElementById("listaProductos");
    lista.innerHTML = "";

    productos.forEach(p => {
        const agotado = p.stock <= 0;
        const tieneDescuento = p.descuento > 0;

        lista.innerHTML += `
            <div class="producto-card">
                <h3>${p.nombre}</h3>

                <div class="producto-img-box">
                    <img src="/img/productos/${p.id}.png"
                         class="producto-img"
                         alt="${p.nombre}">
                </div>

                <p>ID: ${p.id}</p>
                <p>Tipo: ${p.categoria}</p>
                <p>Stock: <span class="stock">${p.stock}</span></p>

                ${
            tieneDescuento
                ? `
                        <p class="precio-original">$${p.precio.toFixed(2)}</p>
                        <p class="descuento">Descuento: ${p.descuento}%</p>
                        <p class="precio">$${p.precioFinal.toFixed(2)}</p>
                      `
                : `
                        <p class="precio">$${p.precio.toFixed(2)}</p>
                      `
        }

                <button onclick="agregarAlCarrito('${p.id}', '${p.nombre}', ${p.precioFinal})"
                        ${agotado ? "disabled" : ""}>
                    ${agotado ? "Agotado" : "Agregar al carrito"}
                </button>
            </div>
        `;
    });
}

function filtrarProductos() {
    const categoria = document.getElementById("filtroCategoria").value;

    if (categoria === "Todos") {
        mostrarProductos(productosGlobales);
        return;
    }

    const filtrados = productosGlobales.filter(
        p => p.categoria === categoria
    );

    mostrarProductos(filtrados);
}

function agregarAlCarrito(id, nombre, precio) {
    carrito.push({
        id: id,
        nombre: nombre,
        precio: precio
    });

    alert(nombre + " agregado al carrito.");
    mostrarCarrito();
}

function eliminarDelCarrito(indice) {
    carrito.splice(indice, 1);
    mostrarCarrito();
}

function mostrarCarrito() {
    const contenedor = document.getElementById("carrito");
    const totalTexto = document.getElementById("totalCarrito");

    if (carrito.length === 0) {
        contenedor.innerHTML = "Carrito vacío.";
        totalTexto.textContent = "$0";
        return;
    }

    let html = "";
    let total = 0;

    carrito.forEach((p, i) => {
        total += p.precio;

        html += `
            <div class="item-carrito">
                <div>
                    <strong>${p.nombre}</strong>
                    <p>ID: ${p.id}</p>
                    <p>Precio: $${p.precio}</p>
                </div>

                <button onclick="eliminarDelCarrito(${i})">
                    Eliminar
                </button>
            </div>
        `;
    });

    contenedor.innerHTML = html;
    totalTexto.textContent = "$" + total;
}

async function comprarCarrito() {
    const resultado = document.getElementById("resultadoCompra");

    if (carrito.length === 0) {
        alert("El carrito está vacío.");
        return;
    }

    const idUsuario = prompt("Ingrese su ID de usuario:", "123");

    if (idUsuario === null || idUsuario === "" || idUsuario <= 0) {
        alert("ID de usuario inválido.");
        return;
    }

    resultado.classList.remove("error");
    resultado.innerHTML = "Procesando compra del carrito...";

    let resumen = "";
    let totalPagado = 0;

    for (const item of carrito) {
        const res = await fetch(`/api/comprar?usuario=${idUsuario}&producto=${item.id}`);
        const data = await res.json();

        if (data.exitosa) {
            totalPagado += item.precio;
        }

        resumen += `
            <div class="resultado-item">
                <strong>${item.nombre}</strong><br>
                Producto: ${data.producto}<br>
                Estado: ${data.estado}<br>
                Mensaje: ${data.mensaje}<br>
                Precio: $${item.precio}
            </div>
        `;
    }

    resumen += `
        <hr>
        <h3>Total pagado: $${totalPagado}</h3>
    `;

    resultado.innerHTML = resumen;

    carrito = [];
    mostrarCarrito();
    cargarInventario();
}

function cerrarSesion() {
    window.location.href = "/";
}