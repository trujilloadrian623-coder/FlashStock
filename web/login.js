async function ingresar() {
    const nombre = document.getElementById("nombre").value.trim();
    const correo = document.getElementById("correo").value.trim();
    const password = document.getElementById("password").value.trim();
    const rol = document.getElementById("rol").value;

    if (nombre === "" || correo === "" || password === "" || rol === "") {
        alert("Complete todos los campos.");
        return;
    }

    const res = await fetch(
        `/api/login?correo=${correo}&password=${password}&rol=${rol}`
    );

    const data = await res.json();

    if (!data.permitido) {
        alert(data.mensaje);
        return;
    }

    localStorage.setItem("nombreUsuario", nombre);
    localStorage.setItem("correoUsuario", correo);
    localStorage.setItem("rolUsuario", rol);

    if (rol === "admin") {
        window.location.href = "/admin.html";
    } else {
        window.location.href = "/usuario.html";
    }
}