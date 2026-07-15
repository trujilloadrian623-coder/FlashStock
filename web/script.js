const estadoEvento = document.getElementById("estadoEvento");

function mostrarPantalla(nombre) {
    document.getElementById("pantalla-inicio").classList.add("oculto");
    document.getElementById("pantalla-simulacion").classList.add("oculto");
    document.getElementById("pantalla-inventario").classList.add("oculto");
    document.getElementById("pantalla-reporte").classList.add("oculto");
    document.getElementById("pantalla-comprasUsuarios").classList.add("oculto");

    if (nombre === "inicio") {
        document.getElementById("pantalla-inicio").classList.remove("oculto");
    }

    if (nombre === "simulacion") {
        document.getElementById("pantalla-simulacion").classList.remove("oculto");
    }

    if (nombre === "inventario") {
        document.getElementById("pantalla-inventario").classList.remove("oculto");
        verInventario();
    }

    if (nombre === "reporte") {
        document.getElementById("pantalla-reporte").classList.remove("oculto");
        verReporte();
    }
    if (nombre === "comprasUsuarios") {
        document.getElementById("pantalla-comprasUsuarios").classList.remove("oculto");
    }
}

async function abrirEvento() {
    const res = await fetch("/api/abrir-evento");
    const data = await res.json();

    const estado = document.getElementById("estadoEvento");

    estado.textContent = "ABIERTO";
    estado.style.color = "#00ff88";

    alert(data.mensaje);
}

async function ejecutarSimulacion() {
    const num = document.getElementById("numeroSolicitudes").value;
    const resultado = document.getElementById("resultadoSimulacion");

    if (num <= 0 || num === "") {
        alert("Ingrese un número válido.");
        return;
    }

    resultado.textContent = "Procesando solicitudes...\nEspere un momento...";

    const res = await fetch(`/api/simular?num=${num}`);
    const data = await res.json();

    resultado.textContent = data.reporte;

    estadoEvento.textContent = "CERRADO";
    estadoEvento.style.color = "#ff2b9b";
}

async function verReporte() {
    const res = await fetch("/api/reporte");
    const data = await res.json();

    const reporte = data.reporte;

    document.getElementById("contenidoReporte").textContent = reporte;

    document.getElementById("mTotal").textContent =
        extraerDato(reporte, "Total solicitudes:");

    document.getElementById("mAceptadas").textContent =
        extraerDato(reporte, "Aceptadas (exitosas):");

    document.getElementById("mRechazadas").textContent =
        extraerDato(reporte, "Rechazadas (sin stock):");

    document.getElementById("mTiempo").textContent =
        extraerDato(reporte, "Tiempo total ejecución (ms):") + " ms";

    document.getElementById("mMemoria").textContent =
        extraerDato(reporte, "Memoria utilizada (KB):") + " KB";
}

function extraerDato(texto, etiqueta) {
    const linea = texto
        .split("\n")
        .find(l => l.startsWith(etiqueta));

    if (!linea) return "0";

    return linea.replace(etiqueta, "").trim();
}

function mostrarDetalleReporte() {
    const detalle = document.getElementById("contenidoReporte");

    if (detalle.classList.contains("oculto")) {
        detalle.classList.remove("oculto");
    } else {
        detalle.classList.add("oculto");
    }
}

async function verInventario() {
    const contenedor = document.getElementById("contenidoInventario");
    contenedor.innerHTML = "Cargando inventario...";

    try {
        const res = await fetch("/api/inventario");
        const productos = await res.json();

        contenedor.innerHTML = "";

        productos.forEach(p => {
            const estado = p.stock > 0 ? "Disponible" : "Agotado";
            const claseEstado = p.stock > 0 ? "disponible" : "agotado";

            contenedor.innerHTML += `
                <div class="producto-card">
                    <h2>${p.nombre}</h2>

                    <p><strong>ID:</strong> ${p.id}</p>

                    <p>
                        <strong>Stock:</strong>
                        ${p.stock} unidades
                    </p>

                    <p>
                        <strong>Precio:</strong>
                        $${p.precio}
                    </p>

                    <p>
                        <strong>Estado:</strong>
                        <span class="${claseEstado}">
                            ${estado}
                        </span>
                    </p>
                </div>
            `;
        });

    } catch (error) {
        console.error(error);
        contenedor.innerHTML =
            "Error al cargar inventario: " + error.message;
        }
    }
async function verComprasUsuarios() {
    const contenedor = document.getElementById("tablaComprasUsuarios");

    contenedor.innerHTML = "Cargando compras de usuarios...";

    try {
        const res = await fetch("/api/compras-usuarios");
        const compras = await res.json();

        if (compras.length === 0) {
            contenedor.innerHTML = "No existen compras registradas.";
            return;
        }

        let html = `
            <table class="tabla-compras">
                <thead>
                    <tr>
                        <th>Usuario</th>
                        <th>Producto</th>
                        <th>Estado</th>
                        <th>Hora</th>
                    </tr>
                </thead>
                <tbody>
        `;

        compras.forEach(c => {
            const fecha = new Date(c.time).toLocaleString();

            html += `
                <tr>
                    <td>${c.usuario}</td>
                    <td>${c.producto}</td>
                    <td>${c.estado}</td>
                    <td>${fecha}</td>
                </tr>
            `;
        });

        html += `
                </tbody>
            </table>
        `;

        contenedor.innerHTML = html;

    } catch (error) {
        contenedor.innerHTML = "Error al cargar compras de usuarios.";
    }
}
function cerrarSesion(){

    window.location.href="/";

}
async function agregarProductoAdmin() {
    const id = document.getElementById("nuevoId").value.trim();
    const nombre = document.getElementById("nuevoNombre").value.trim();
    const stock = document.getElementById("nuevoStock").value;
    const precio = document.getElementById("nuevoPrecio").value;
    const categoria = document.getElementById("nuevaCategoria").value;

    if (id === "" || nombre === "" || stock === "" || precio === "") {
        alert("Complete todos los campos del producto.");
        return;
    }

    const nombreUrl = encodeURIComponent(nombre);

    const res = await fetch(
        `/api/agregar-producto?id=${id}&nombre=${nombreUrl}&stock=${stock}&precio=${precio}&categoria=${categoria}`
    );

    const data = await res.json();

    alert(data.mensaje);

    verInventario();

    document.getElementById("nuevoId").value = "";
    document.getElementById("nuevoNombre").value = "";
    document.getElementById("nuevoStock").value = "";
    document.getElementById("nuevoPrecio").value = "";
}
async function aplicarDescuentoAdmin() {
    const id = document.getElementById("descuentoId").value.trim();
    const descuento = document.getElementById("descuentoValor").value;

    if (id === "" || descuento === "") {
        alert("Ingrese el ID del producto y el descuento.");
        return;
    }

    const res = await fetch(
        `/api/descuento-producto?id=${id}&descuento=${descuento}`
    );

    const data = await res.json();

    alert(data.mensaje);

    verInventario();

    document.getElementById("descuentoId").value = "";
    document.getElementById("descuentoValor").value = "";
}