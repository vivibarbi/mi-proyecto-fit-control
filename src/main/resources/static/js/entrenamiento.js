let ejercicios = [];
let misEjercicios = [];
let ejercicioEditandoId = null;

let rutinas = [];
let rutinaEditandoId = null;

let graficoRendimiento = null;
let entrenamientosProgreso = [];

// AUTENTICACIÓN
// Obtener token CSRF
async function obtenerCsrf() {

    const respuesta = await fetch("/api/auth/csrf", {
        method: "GET",
        credentials: "same-origin",
        headers: {
            "Accept": "application/json"
        }
    });

    if (!respuesta.ok) {
        throw new Error("No se pudo obtener el token CSRF");
    }

    return await respuesta.json();
}


// Comprobar autenticación
async function comprobarUsuario() {

    const respuesta = await fetch("/api/auth/me", {
        method: "GET",
        credentials: "same-origin",
        headers: {
            "Accept": "application/json"
        }
    });

    if (respuesta.status === 401) {
        window.location.href = "/index.html";
        return false;
    }

    if (!respuesta.ok) {
        throw new Error("No se pudo verificar tu sesión");
    }

    const usuario = await respuesta.json();

    const nombre = usuario.nombre ||
                  usuario.name ||
                  usuario.username ||
                  usuario.email ||
                  "Usuario";

    document.getElementById("nombreUsuario").textContent =
        nombre.toUpperCase();

    return usuario;
}


// Cerrar sesión
async function cerrarSesion() {

    try {

        const csrf = await obtenerCsrf();

        const respuesta = await fetch("/api/auth/logout", {

            method: "POST",
            credentials: "same-origin",

            headers: {
                [csrf.headerName]: csrf.token
            }

        });

        if (!respuesta.ok) {
            throw new Error("No se pudo cerrar sesión");
        }

        window.location.href = "/index.html";

    } catch (error) {

        console.error(error);
        alert(error.message);

    }

}

window.cerrarSesion = cerrarSesion;


// EJERCICIOS
// Consultar catálogo de ejercicios
async function cargarEjercicios() {

    const respuesta = await fetch("/api/ejercicios", {

        method: "GET",
        credentials: "same-origin",

        headers: {
            "Accept": "application/json"
        }

    });

    if (respuesta.status === 401) {
        window.location.href = "/index.html";
        return;
    }

    if (!respuesta.ok) {
        throw new Error("No se pudieron cargar los ejercicios");
    }

    ejercicios = await respuesta.json();

    mostrarEjercicios(ejercicios);

}


// Consultar ejercicios personalizados
async function cargarMisEjercicios() {

    const respuesta = await fetch("/api/ejercicios/mis-ejercicios", {

        method: "GET",
        credentials: "same-origin",

        headers: {
            "Accept": "application/json"
        }

    });

    if (respuesta.status === 401) {
        window.location.href = "/index.html";
        return;
    }

    if (!respuesta.ok) {
        throw new Error("No se pudieron cargar tus ejercicios");
    }

    const datos = await respuesta.json();

    misEjercicios = datos.filter(ejercicio => ejercicio.activo !== false);

    mostrarEjercicios(misEjercicios);

}


// Mostrar ejercicios en pantalla
function mostrarEjercicios(lista) {
    const contenedor = document.getElementById("listaEjercicios");
    contenedor.replaceChildren();

    if (!lista || lista.length === 0) {
        contenedor.textContent = "No hay ejercicios disponibles.";
        return;
    }

    lista.forEach(ejercicio => {
        const tarjeta = document.createElement("div");
        tarjeta.className = "card mb-3";

        const cuerpo = document.createElement("div");
        cuerpo.className = "card-body";

        const titulo = document.createElement("h5");
        titulo.className = "card-title";
        titulo.textContent = ejercicio.nombre || "Ejercicio";

        const grupo = document.createElement("p");
        grupo.textContent =
            `Grupo muscular: ${ejercicio.grupoMuscular || "No especificado"}`;

        const tipo = document.createElement("p");
        tipo.textContent =
            `Tipo: ${ejercicio.tipoEjercicio || "No especificado"}`;

        const nivel = document.createElement("p");
        nivel.textContent =
            `Dificultad: ${ejercicio.nivelDificultad || "No especificada"}`;

        const descripcion = document.createElement("p");
        descripcion.textContent =
            ejercicio.descripcion || "Sin descripción.";

        cuerpo.append(titulo, grupo, tipo, nivel, descripcion);

        if (ejercicio.esPersonalizado) {
            const etiqueta = document.createElement("span");
            etiqueta.className = "badge bg-primary me-2";
            etiqueta.textContent = "Personalizado";

            const botonEditar = document.createElement("button");
            botonEditar.type = "button";
            botonEditar.className = "btn btn-sm btn-outline-primary me-2";
            botonEditar.textContent = "Editar";
            botonEditar.dataset.accion = "editar";
            botonEditar.dataset.id = ejercicio.id;

            const botonEliminar = document.createElement("button");
            botonEliminar.type = "button";
            botonEliminar.className = "btn btn-sm btn-outline-danger";
            botonEliminar.textContent = "Eliminar";
            botonEliminar.dataset.accion = "eliminar";
            botonEliminar.dataset.id = ejercicio.id;

            cuerpo.append(etiqueta, botonEditar, botonEliminar);
        }

        tarjeta.appendChild(cuerpo);
        contenedor.appendChild(tarjeta);
    });
}


// BOTONES DE EJERCICIOS


function configurarBotonesEjercicios() {
    const btnCatalogo = document.getElementById("btnMostrarCatalogo");
    const btnMisEjercicios = document.getElementById("btnMostrarMisEjercicios");
    const btnFormulario = document.getElementById("btnMostrarFormularioEjercicio");
    const formulario = document.getElementById("formularioEjercicio");
    const btnCancelar = document.getElementById("btnCancelarEjercicio");

    btnCatalogo.addEventListener("click", async () => {
        try {
            await cargarEjercicios();
        } catch (error) {
            mostrarMensajeEjercicios(error.message, "text-danger");
        }
    });

    btnMisEjercicios.addEventListener("click", async () => {
        try {
            await cargarMisEjercicios();
        } catch (error) {
            mostrarMensajeEjercicios(error.message, "text-danger");
        }
    });

    btnFormulario.addEventListener("click", () => {
        formulario.hidden = false;
    });

    btnCancelar.addEventListener("click", () => {
        ejercicioEditandoId = null;

        document.getElementById("formCrearEjercicio").reset();
        document.getElementById("formularioEjercicio").hidden = true;

        document.querySelector(
            '#formCrearEjercicio button[type="submit"]'
        ).textContent = "Guardar ejercicio";
    });

    document.getElementById("formCrearEjercicio")
        .addEventListener("submit", crearEjercicio);


    document.getElementById("listaEjercicios").addEventListener("click", async (event) => {
        const boton = event.target.closest("button[data-accion]");

        if (!boton) return;

        const id = boton.dataset.id;

        if (boton.dataset.accion === "editar") {
            editarEjercicio(id);
        }

        if (boton.dataset.accion === "eliminar") {
            await eliminarEjercicio(id);
        }
    });


}



// Mostrar mensajes
function mostrarMensajeEjercicios(mensaje, clase) {

    const elemento =
        document.getElementById("mensajeEjercicios");

    elemento.textContent = mensaje;
    elemento.className = "mb-3 " + clase;

}



// INICIALIZACIÓN

document.addEventListener("DOMContentLoaded", async () => {

    try {

        const usuario = await comprobarUsuario();

        if (!usuario) return;

        configurarBotonesEjercicios();
        await cargarEjercicios();
        
        configurarRutinas();
        await cargarRutinas();

        await cargarEjerciciosParaEntrenamiento();
        configurarEntrenamiento();

        configurarProgreso();

    } catch (error) {

        console.error(error);

        mostrarMensajeEjercicios(
            "No se pudo cargar el módulo de ejercicios.",
            "text-danger"
        );

        mostrarMensajeRutinas(
            "No se pudo cargar el módulo de rutinas.",
            "text-danger"
        );

    }

});

//crear ejercicio catalogo personalizado

async function crearEjercicio(event) {
    event.preventDefault();

    const formulario = document.getElementById("formCrearEjercicio");
    const botonGuardar = formulario.querySelector('button[type="submit"]');

    const ejercicio = {
        nombre: document.getElementById("nombreEjercicio").value.trim(),
        descripcion: document.getElementById("descripcionEjercicio").value.trim(),
        grupoMuscular: document.getElementById("grupoMuscular").value,
        musculoPrincipal: document.getElementById("musculoPrincipal").value.trim(),
        musculosSecundarios: document.getElementById("musculosSecundarios").value.trim(),
        equipamiento: document.getElementById("equipamiento").value.trim(),
        tipoEjercicio: document.getElementById("tipoEjercicio").value,
        nivelDificultad: document.getElementById("nivelDificultad").value,
        instrucciones: document.getElementById("instruccionesEjercicio").value.trim(),
        urlImagen: document.getElementById("urlImagen").value.trim()
    };

    const estaEditando = ejercicioEditandoId !== null;

    try {
        botonGuardar.disabled = true;
        botonGuardar.textContent =
            ejercicioEditandoId !== null
            ? "Actualizar ejercicio"
            : "Guardar ejercicio";

        const csrf = await obtenerCsrf();

        const url = estaEditando
            ? `/api/ejercicios/${ejercicioEditandoId}`
            : "/api/ejercicios";

        const respuesta = await fetch(url, {
            method: estaEditando ? "PUT" : "POST",
            credentials: "same-origin",
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json",
                [csrf.headerName]: csrf.token
            },
            body: JSON.stringify(ejercicio)
        });

        if (respuesta.status === 401) {
            window.location.href = "/index.html";
            return;
        }

        if (!respuesta.ok) {
            let mensaje = estaEditando
                ? "No se pudo actualizar el ejercicio."
                : "No se pudo guardar el ejercicio.";

            try {
                const error = await respuesta.json();
                mensaje = error.message || error.mensaje || mensaje;
            } catch (_) {
                // La respuesta no contiene JSON.
            }

            throw new Error(mensaje);
        }

        ejercicioEditandoId = null;
        formulario.reset();

        document.getElementById("formularioEjercicio").hidden = true;

        mostrarMensajeEjercicios(
            estaEditando
                ? "Ejercicio actualizado correctamente."
                : "Ejercicio creado correctamente.",
            "text-success"
        );

        await cargarMisEjercicios();

    } catch (error) {
        console.error("Error al guardar ejercicio:", error);
        mostrarMensajeEjercicios(error.message, "text-danger");

    } finally {
        botonGuardar.disabled = false;
        botonGuardar.textContent = "Guardar ejercicio";
    }
}

// función para editar

function editarEjercicio(id) {
    const ejercicio = [...ejercicios, ...misEjercicios]
        .find(item => String(item.id) === String(id));

    if (!ejercicio || !ejercicio.esPersonalizado) {
        mostrarMensajeEjercicios(
            "No puedes editar este ejercicio.",
            "text-danger"
        );
        return;
    }

    ejercicioEditandoId = ejercicio.id;

    document.getElementById("nombreEjercicio").value =
        ejercicio.nombre || "";

    document.getElementById("descripcionEjercicio").value =
        ejercicio.descripcion || "";

    document.getElementById("grupoMuscular").value =
        ejercicio.grupoMuscular || "";

    document.getElementById("musculoPrincipal").value =
        ejercicio.musculoPrincipal || "";

    document.getElementById("musculosSecundarios").value =
        Array.isArray(ejercicio.musculosSecundarios)
            ? ejercicio.musculosSecundarios.join(", ")
            : ejercicio.musculosSecundarios || "";

    document.getElementById("equipamiento").value =
        ejercicio.equipamiento || "";

    document.getElementById("tipoEjercicio").value =
        ejercicio.tipoEjercicio || "";

    document.getElementById("nivelDificultad").value =
        ejercicio.nivelDificultad || "";

    document.getElementById("urlImagen").value =
        ejercicio.urlImagen || "";

    document.getElementById("instruccionesEjercicio").value =
        ejercicio.instrucciones || "";

    document.getElementById("formularioEjercicio").hidden = false;

    const botonGuardar = document.querySelector(
        '#formCrearEjercicio button[type="submit"]'
    );

    botonGuardar.textContent = "Actualizar ejercicio";

    document.getElementById("formularioEjercicio")
        .scrollIntoView({ behavior: "smooth" });
}


//función para eliminar

async function eliminarEjercicio(id) {
    const confirmar = confirm(
        "¿Estás seguro de que deseas eliminar este ejercicio?"
    );

    if (!confirmar) return;

    try {
        const csrf = await obtenerCsrf();

        const respuesta = await fetch(`/api/ejercicios/${id}`, {
            method: "DELETE",
            credentials: "same-origin",
            headers: {
                "Accept": "application/json",
                [csrf.headerName]: csrf.token
            }
        });

        if (respuesta.status === 401) {
            window.location.href = "/index.html";
            return;
        }

        if (!respuesta.ok) {
            let mensaje = "No se pudo eliminar el ejercicio.";

            try {
                const error = await respuesta.json();
                mensaje = error.message || error.mensaje || mensaje;
            } catch (_) {
                // La respuesta no contiene JSON.
            }

            throw new Error(mensaje);
        }

        if (String(ejercicioEditandoId) === String(id)) {
            ejercicioEditandoId = null;
            document.getElementById("formCrearEjercicio").reset();
            document.getElementById("formularioEjercicio").hidden = true;
        }

        mostrarMensajeEjercicios(
            "Ejercicio eliminado correctamente.",
            "text-success"
        );

        await cargarMisEjercicios();

    } catch (error) {
        console.error("Error al eliminar ejercicio:", error);
        mostrarMensajeEjercicios(error.message, "text-danger");
    }
}


//   RUTINAS

// Mostrar mensajes de rutinas
function mostrarMensajeRutinas(mensaje, clase) {
    const elemento = document.getElementById("mensajeRutinas");

    elemento.textContent = mensaje;
    elemento.className = "my-3 " + clase;
}


// Cargar rutinas del usuario
async function cargarRutinas() {

    const respuesta = await fetch("/api/rutinas", {
        method: "GET",
        credentials: "same-origin",
        headers: {
            "Accept": "application/json"
        }
    });

    if (respuesta.status === 401) {
        window.location.href = "/index.html";
        return;
    }

    if (!respuesta.ok) {
        throw new Error("No se pudieron cargar las rutinas.");
    }

    rutinas = await respuesta.json();

    mostrarRutinas(rutinas);
    cargarRutinasEnSelector();
}


// Cargar las rutinas en el selector de entrenamiento
function cargarRutinasEnSelector() {

    const selector = document.getElementById("rutinaSeleccionada");

    if (!selector) return;

    // Conservar la opción de entrenamiento libre
    selector.replaceChildren();

    const opcionLibre = document.createElement("option");
    opcionLibre.value = "";
    opcionLibre.textContent = "Entrenamiento libre";

    selector.appendChild(opcionLibre);

    if (!rutinas || rutinas.length === 0) {
        return;
    }

    rutinas.forEach(rutina => {

        const opcion = document.createElement("option");

        opcion.value = rutina.id;
        opcion.textContent = rutina.nombre;

        selector.appendChild(opcion);
    });
}


// Mostrar rutinas
function mostrarRutinas(lista) {

    const contenedor = document.getElementById("listaRutinas");
    contenedor.replaceChildren();

    if (!lista || lista.length === 0) {
        contenedor.textContent = "Todavía no tienes rutinas creadas.";
        return;
    }

    lista.forEach(rutina => {

        const tarjeta = document.createElement("div");
        tarjeta.className = "col-md-6 col-lg-4";

        const card = document.createElement("div");
        card.className = "card h-100";

        const cuerpo = document.createElement("div");
        cuerpo.className = "card-body";

        const titulo = document.createElement("h5");
        titulo.className = "card-title";
        titulo.textContent = rutina.nombre;

        const descripcion = document.createElement("p");
        descripcion.textContent =
            rutina.descripcion || "Sin descripción.";

        const dias = document.createElement("p");
        dias.textContent = "Días: " +
            (rutina.dias && rutina.dias.length
                ? rutina.dias.join(", ")
                : "Sin días asignados");

        // Lista de ejercicios
        const tituloEjercicios = document.createElement("p");
        tituloEjercicios.className = "mb-1 fw-semibold";
        tituloEjercicios.textContent = "Ejercicios:";

        const listaEjercicios = document.createElement("ul");
        listaEjercicios.className = "small ps-3 mb-2";

        (rutina.ejercicios || []).forEach(item => {

            const ejercicio = ejercicios.find(e =>
                Number(e.id) === Number(item.ejercicioId)
            );

            const nombreEjercicio = ejercicio
                ? ejercicio.nombre
                : "Ejercicio #" + item.ejercicioId;

            const elemento = document.createElement("li");

            elemento.textContent =
                `${nombreEjercicio} — ${item.peso} kg · ` +
                `${item.repeticiones} rep. · ${item.series} series`;

            listaEjercicios.appendChild(elemento);
        });

        const cantidad = document.createElement("p");
        cantidad.className = "text-muted small mb-0";
        cantidad.textContent =
            `${(rutina.ejercicios || []).length} ejercicios`;

        // Botón editar
        const btnEditar = document.createElement("button");
        btnEditar.type = "button";
        btnEditar.className = "btn btn-primary btn-sm me-2";
        btnEditar.textContent = "Editar";

        btnEditar.addEventListener("click", () => {
            editarRutina(rutina.id);
        });

        // Botón eliminar
        const btnEliminar = document.createElement("button");
        btnEliminar.type = "button";
        btnEliminar.className = "btn btn-danger btn-sm";
        btnEliminar.textContent = "Eliminar";

        btnEliminar.addEventListener("click", () => {
            eliminarRutina(rutina.id);
        });

        const acciones = document.createElement("div");
        acciones.className = "mt-3";

        acciones.append(btnEditar, btnEliminar);

        cuerpo.append(
            titulo,
            descripcion,
            dias,
            tituloEjercicios,
            listaEjercicios,
            cantidad,
            acciones
        );

        card.appendChild(cuerpo);
        tarjeta.appendChild(card);
        contenedor.appendChild(tarjeta);
    });
}


// Crear una fila para añadir ejercicio a la rutina
function crearFilaEjercicioRutina() {

    const contenedor = document.getElementById("ejerciciosRutina");

    // Eliminar mensaje inicial si existe
    const mensaje = contenedor.querySelector("p");
    if (mensaje) {
        mensaje.remove();
    }

    const fila = document.createElement("div");
    fila.className = "card p-3 mb-3 ejercicio-rutina";

    const select = document.createElement("select");
    select.className = "form-select mb-2 seleccionEjercicioRutina";
    select.required = true;

    const opcionInicial = document.createElement("option");
    opcionInicial.value = "";
    opcionInicial.textContent = "Seleccionar ejercicio";
    select.appendChild(opcionInicial);

    // Usamos el catálogo ya cargado
    const ejerciciosDisponibles = ejercicios.filter(e =>
        e.activo !== false &&
        (!e.esPersonalizado || e.activo !== false)
    );

    ejerciciosDisponibles.forEach(ejercicio => {

        const opcion = document.createElement("option");
        opcion.value = ejercicio.id;
        opcion.textContent =
            ejercicio.nombre +
            (ejercicio.esPersonalizado ? " (Personalizado)" : "");

        select.appendChild(opcion);
    });

    // Series
    const series = crearCampoRutina("Series", "number", 3);
    series.min = 1;
    series.required = true;

    // Repeticiones
    const repeticiones = crearCampoRutina("Repeticiones", "number", 12);
    repeticiones.min = 1;
    repeticiones.required = true;

    // Peso
    const peso = crearCampoRutina("Peso (kg)", "number", 0);
    peso.min = 0;
    peso.step = "0.1";

    // Descanso
    const descanso = crearCampoRutina("Descanso (segundos)", "number", 60);
    descanso.min = 0;

    const botonEliminar = document.createElement("button");
    botonEliminar.type = "button";
    botonEliminar.className = "btn btn-outline-danger mt-2";
    botonEliminar.textContent = "Quitar ejercicio";

    botonEliminar.addEventListener("click", () => {
        fila.remove();

        if (contenedor.querySelectorAll(".ejercicio-rutina").length === 0) {
            const mensajeVacio = document.createElement("p");
            mensajeVacio.textContent =
                "Selecciona los ejercicios que formarán parte de tu rutina.";
            contenedor.appendChild(mensajeVacio);
        }
    });

    fila.append(
        select,
        series,
        repeticiones,
        peso,
        descanso,
        botonEliminar
    );

    contenedor.appendChild(fila);
}


// Crear campos numéricos
function crearCampoRutina(placeholder, tipo, valorInicial) {

    const input = document.createElement("input");

    input.type = tipo;
    input.className = "form-control mb-2";
    input.placeholder = placeholder;
    input.value = valorInicial;

    input.setAttribute("aria-label", placeholder);

    return input;
}


// Obtener los ejercicios seleccionados en el formulario
function obtenerEjerciciosFormularioRutina() {

    const filas = document.querySelectorAll(".ejercicio-rutina");

    const resultado = [];

    filas.forEach(fila => {

        const ejercicioId =
            fila.querySelector(".seleccionEjercicioRutina").value;

        const campos = fila.querySelectorAll("input");

        if (!ejercicioId) {
            throw new Error("Selecciona un ejercicio en cada fila.");
        }

        resultado.push({
            ejercicioId: Number(ejercicioId),
            series: Number(campos[0].value),
            repeticiones: Number(campos[1].value),
            peso: Number(campos[2].value),
            descanso: Number(campos[3].value)
        });
    });

    if (resultado.length === 0) {
        throw new Error("Añade al menos un ejercicio a la rutina.");
    }

    return resultado;
}


// Configurar botones de rutinas
function configurarRutinas() {

    const botonMostrar = document.getElementById("btnMostrarFormularioRutina");
    const formulario = document.getElementById("formularioRutina");
    const botonCancelar = document.getElementById("btnCancelarRutina");
    const botonAgregar = document.getElementById("btnAgregarEjercicioRutina");
    const formularioCrear = document.getElementById("formCrearRutina");

    if (!botonMostrar || !formulario) {
        console.error("No se encontró el botón o formulario de rutinas.");
        return;
    }

    botonMostrar.addEventListener("click", function (event) {
        event.preventDefault();
        formulario.hidden = false;
    });

    if (botonCancelar) {
        botonCancelar.addEventListener("click", function () {
            formulario.hidden = true;
        });
    }

    if (botonAgregar) {
        botonAgregar.addEventListener("click", function (event) {
            event.preventDefault();

            const contenedor = document.getElementById("ejerciciosRutina");

            if (contenedor) {
                contenedor.appendChild(crearFilaEjercicioRutina());
            }
        });
    }

    if (formularioCrear) {
        formularioCrear.addEventListener("submit", guardarRutina);
    }

    console.log("Eventos de rutinas configurados correctamente.");
}


// Guardar o actualizar rutina
async function guardarRutina(event) {

    event.preventDefault();

    const formulario = document.getElementById("formCrearRutina");

    const botonGuardar = formulario.querySelector('button[type="submit"]');

    const estaEditando = rutinaEditandoId !== null;

    try {

        botonGuardar.disabled = true;
        botonGuardar.textContent = estaEditando
            ? "Actualizando rutina..."
            : "Guardando rutina...";

        const dias = Array.from(
            document.querySelectorAll(
                'input[name="diasRutina"]:checked'
            )
        ).map(input => input.value);

        const rutina = {

            nombre: document.getElementById("nombreRutina").value.trim(),

            descripcion: document.getElementById("descripcionRutina").value.trim(),

            dias: dias,

            ejercicios: obtenerEjerciciosFormularioRutina()
        };

        const csrf = await obtenerCsrf();

        const url = estaEditando
            ? `/api/rutinas/${rutinaEditandoId}`
            : "/api/rutinas";

        const respuesta = await fetch(url, {

            method: estaEditando ? "PUT" : "POST",

            credentials: "same-origin",

            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json",
                [csrf.headerName]: csrf.token
            },

            body: JSON.stringify(rutina)
        });

        if (respuesta.status === 401) {
            window.location.href = "/index.html";
            return;
        }

        if (!respuesta.ok) {

            let mensaje = estaEditando
                ? "No se pudo actualizar la rutina."
                : "No se pudo guardar la rutina.";

            try {
                const error = await respuesta.json();
                mensaje = error.mensaje || error.message || mensaje;
            } catch (_) {
                // Respuesta no JSON
            }

            throw new Error(mensaje);
        }

        formulario.reset();

        document.getElementById("ejerciciosRutina").replaceChildren();

        document.getElementById("formularioRutina").hidden = true;

        rutinaEditandoId = null;

        botonGuardar.textContent = "Guardar rutina";

        mostrarMensajeRutinas(
            estaEditando
                ? "Rutina actualizada correctamente."
                : "Rutina creada correctamente.",
            "text-success"
        );

        await cargarRutinas();

    } catch (error) {

        console.error("Error al guardar rutina:", error);

        mostrarMensajeRutinas(
            error.message,
            "text-danger"
        );

    } finally {

        botonGuardar.disabled = false;
        botonGuardar.textContent = "Guardar rutina";
    }
}


 // Editar rutina
function editarRutina(id) {

    const rutina = rutinas.find(r => Number(r.id) === Number(id));

    if (!rutina) {
        mostrarMensajeRutinas(
            "No se encontró la rutina.",
            "text-danger"
        );
        return;
    }

    rutinaEditandoId = rutina.id;

    // Cargar nombre y descripción
    document.getElementById("nombreRutina").value =
        rutina.nombre || "";

    document.getElementById("descripcionRutina").value =
        rutina.descripcion || "";

    // Recuperar días seleccionados
    document.querySelectorAll(
        'input[name="diasRutina"]'
    ).forEach(input => {
        input.checked = (rutina.dias || []).includes(input.value);
    });

    // Limpiar ejercicios anteriores
    const contenedor = document.getElementById("ejerciciosRutina");
    contenedor.replaceChildren();

    // Recuperar ejercicios de la rutina
    (rutina.ejercicios || []).forEach(ejercicio => {

        crearFilaEjercicioRutina();

        const filas = contenedor.querySelectorAll(".ejercicio-rutina");
        const fila = filas[filas.length - 1];

        fila.querySelector(".seleccionEjercicioRutina").value =
            ejercicio.ejercicioId;

        const campos = fila.querySelectorAll("input");

        campos[0].value = ejercicio.series;
        campos[1].value = ejercicio.repeticiones;
        campos[2].value = ejercicio.peso;
        campos[3].value = ejercicio.descanso;
    });

    // Mostrar formulario
    document.getElementById("formularioRutina").hidden = false;

    // Cambiar texto del botón
    const botonGuardar = document.querySelector(
        "#formCrearRutina button[type='submit']"
    );

    botonGuardar.textContent = "Actualizar rutina";

    mostrarMensajeRutinas(
        "Editando rutina: " + rutina.nombre,
        "text-primary"
    );

    document.getElementById("formularioRutina")
        .scrollIntoView({ behavior: "smooth" });
}


 // Eliminar rutina
async function eliminarRutina(id) {

    const rutina = rutinas.find(r => Number(r.id) === Number(id));

    if (!rutina) {
        mostrarMensajeRutinas(
            "No se encontró la rutina.",
            "text-danger"
        );
        return;
    }

    const confirmar = confirm(
        `¿Estás seguro de eliminar la rutina "${rutina.nombre}"?`
    );

    if (!confirmar) {
        return;
    }

    try {

        const csrf = await obtenerCsrf();

        const respuesta = await fetch(`/api/rutinas/${id}`, {

            method: "DELETE",

            credentials: "same-origin",

            headers: {
                "Accept": "application/json",
                [csrf.headerName]: csrf.token
            }
        });

        if (respuesta.status === 401) {
            window.location.href = "/index.html";
            return;
        }

        if (!respuesta.ok) {

            let mensaje = "No se pudo eliminar la rutina.";

            try {
                const error = await respuesta.json();
                mensaje = error.mensaje || error.message || mensaje;
            } catch (_) {
                // Respuesta no JSON
            }

            throw new Error(mensaje);
        }

        mostrarMensajeRutinas(
            "Rutina eliminada correctamente.",
            "text-success"
        );

        await cargarRutinas();

    } catch (error) {

        console.error("Error al eliminar rutina:", error);

        mostrarMensajeRutinas(
            error.message,
            "text-danger"
        );
    }
}



// ENTRENAMIENTO

// Cargar ejercicios personalizados sin cambiar el catálogo visible.
async function cargarEjerciciosParaEntrenamiento() {
    try {
        const respuesta = await fetch("/api/ejercicios/mis-ejercicios", {
            method: "GET",
            credentials: "same-origin",
            headers: {
                "Accept": "application/json"
            }
        });

        if (respuesta.status === 401) {
            window.location.href = "/index.html";
            return;
        }

        if (!respuesta.ok) {
            throw new Error("No se pudieron cargar tus ejercicios personalizados.");
        }

        const datos = await respuesta.json();

        misEjercicios = datos.filter(e => e.activo !== false);

    } catch (error) {
        console.warn("No se pudieron cargar los ejercicios personalizados:", error);
    }
}


// Combinar catálogo y ejercicios propios sin duplicados.
function obtenerEjerciciosDisponiblesEntrenamiento() {
    const todos = [...ejercicios, ...misEjercicios];
    const unicos = new Map();

    todos.forEach(ejercicio => {
        if (ejercicio.activo !== false) {
            unicos.set(String(ejercicio.id), ejercicio);
        }
    });

    return Array.from(unicos.values());
}


// Cargar rutinas en el selector.
function cargarRutinasEnSelector() {
    const selector = document.getElementById("rutinaSeleccionada");

    selector.replaceChildren();

    const opcionLibre = document.createElement("option");
    opcionLibre.value = "";
    opcionLibre.textContent = "Entrenamiento libre";
    selector.appendChild(opcionLibre);

    rutinas
        .filter(rutina => rutina.activo !== false)
        .forEach(rutina => {
            const opcion = document.createElement("option");
            opcion.value = rutina.id;
            opcion.textContent = rutina.nombre;
            selector.appendChild(opcion);
        });
}


// Crear una fila de ejercicio realizado.
function crearFilaEjercicioEntrenamiento(datos = {}) {
    const contenedor = document.getElementById("ejerciciosEntrenamiento");

    // Quitar mensaje inicial o mensaje de lista vacía.
    const mensaje = contenedor.querySelector("p");
    if (mensaje) mensaje.remove();

    const fila = document.createElement("div");
    fila.className = "card p-3 mb-3 ejercicio-entrenamiento";

    const selector = document.createElement("select");
    selector.className = "form-select mb-3 seleccionEjercicioEntrenamiento";
    selector.required = true;

    const opcionInicial = document.createElement("option");
    opcionInicial.value = "";
    opcionInicial.textContent = "Seleccionar ejercicio";
    selector.appendChild(opcionInicial);

    const disponibles = obtenerEjerciciosDisponiblesEntrenamiento();

    disponibles.forEach(ejercicio => {
        const opcion = document.createElement("option");
        opcion.value = ejercicio.id;
        opcion.textContent = ejercicio.nombre +
            (ejercicio.esPersonalizado ? " (Personalizado)" : "");
        selector.appendChild(opcion);
    });

    // Si el ejercicio pertenece a una rutina pero no aparece en el catálogo.
    if (datos.ejercicioId != null &&
        !disponibles.some(e => Number(e.id) === Number(datos.ejercicioId))) {

        const opcion = document.createElement("option");
        opcion.value = datos.ejercicioId;
        opcion.textContent = datos.nombreEjercicio ||
            "Ejercicio #" + datos.ejercicioId;
        selector.appendChild(opcion);
    }

    if (datos.ejercicioId != null) {
        selector.value = String(datos.ejercicioId);
    }

    const filaCampos = document.createElement("div");
    filaCampos.className = "row g-2";

    function crearCampo(etiqueta, valor, clase) {
        const columna = document.createElement("div");
        columna.className = "col-md-4";

        const label = document.createElement("label");
        label.className = "form-label";
        label.textContent = etiqueta;

        const input = document.createElement("input");
        input.type = "number";
        input.className = "form-control " + clase;
        input.min = "0";
        input.step = clase === "pesoEntrenamiento" ? "0.1" : "1";
        input.value = valor;
        input.required = true;

        columna.append(label, input);
        return columna;
    }

    filaCampos.append(
        crearCampo(
            "Series realizadas",
            datos.seriesRealizadas ?? datos.series ?? 3,
            "seriesEntrenamiento"
        ),
        crearCampo(
            "Repeticiones realizadas",
            datos.repeticionesRealizadas ?? datos.repeticiones ?? 12,
            "repeticionesEntrenamiento"
        ),
        crearCampo(
            "Peso utilizado (kg)",
            datos.pesoUtilizado ?? datos.peso ?? 0,
            "pesoEntrenamiento"
        )
    );

    const completar = document.createElement("div");
    completar.className = "form-check mt-3";

    const checkbox = document.createElement("input");
    checkbox.type = "checkbox";
    checkbox.className = "form-check-input ejercicioCompletado";
    checkbox.checked = datos.completado !== false;

    const labelCompletar = document.createElement("label");
    labelCompletar.className = "form-check-label";
    labelCompletar.textContent = "Ejercicio completado";

    completar.append(checkbox, labelCompletar);

    const botonQuitar = document.createElement("button");
    botonQuitar.type = "button";
    botonQuitar.className = "btn btn-outline-danger btn-sm mt-3";
    botonQuitar.textContent = "Quitar ejercicio";

    botonQuitar.addEventListener("click", () => {
        fila.remove();

        if (!contenedor.querySelector(".ejercicio-entrenamiento")) {
            const mensajeVacio = document.createElement("p");
            mensajeVacio.textContent =
                "Selecciona una rutina o añade ejercicios para comenzar.";
            contenedor.appendChild(mensajeVacio);
        }
    });

    fila.append(selector, filaCampos, completar, botonQuitar);
    contenedor.appendChild(fila);

    return fila;
}


// Mostrar los ejercicios de una rutina seleccionada.
function cargarEjerciciosDeRutinaEnEntrenamiento() {
    const selector = document.getElementById("rutinaSeleccionada");
    const contenedor = document.getElementById("ejerciciosEntrenamiento");

    contenedor.replaceChildren();

    if (!selector.value) {
        const mensaje = document.createElement("p");
        mensaje.textContent =
            "Entrenamiento libre: añade los ejercicios que realizaste.";
        contenedor.appendChild(mensaje);
        return;
    }

    const rutina = rutinas.find(
        r => String(r.id) === String(selector.value)
    );

    if (!rutina) {
        mostrarMensajeEntrenamiento(
            "No se encontró la rutina seleccionada.",
            "text-danger"
        );
        return;
    }

    (rutina.ejercicios || []).forEach(ejercicio => {
        crearFilaEjercicioEntrenamiento({
            ejercicioId: ejercicio.ejercicioId,
            series: ejercicio.series,
            repeticiones: ejercicio.repeticiones,
            peso: ejercicio.peso,
            completado: true
        });
    });

    if (!rutina.ejercicios || rutina.ejercicios.length === 0) {
        const mensaje = document.createElement("p");
        mensaje.textContent = "Esta rutina no tiene ejercicios.";
        contenedor.appendChild(mensaje);
    }
}


// Mostrar mensajes de entrenamiento.
function mostrarMensajeEntrenamiento(mensaje, clase) {
    const elemento = document.getElementById("mensajeEntrenamiento");

    elemento.textContent = mensaje;
    elemento.className = "mt-3 " + clase;
}


// Obtener fecha local en formato yyyy-MM-dd.
function obtenerFechaLocal() {
    const ahora = new Date();
    const anio = ahora.getFullYear();
    const mes = String(ahora.getMonth() + 1).padStart(2, "0");
    const dia = String(ahora.getDate()).padStart(2, "0");

    return `${anio}-${mes}-${dia}`;
}


// Configurar formulario de entrenamiento.
function configurarEntrenamiento() {
    const formulario = document.getElementById("formRegistrarEntrenamiento");
    const selectorRutina = document.getElementById("rutinaSeleccionada");
    const botonAgregar = document.getElementById(
        "btnAgregarEjercicioEntrenamiento"
    );

    document.getElementById("fechaEntrenamiento").value = obtenerFechaLocal();

    cargarRutinasEnSelector();

    selectorRutina.addEventListener("change", () => {
        cargarEjerciciosDeRutinaEnEntrenamiento();
    });

    botonAgregar.addEventListener("click", () => {
        crearFilaEjercicioEntrenamiento();
    });

    formulario.addEventListener("submit", guardarEntrenamiento);
}


// Guardar entrenamiento en el backend.
async function guardarEntrenamiento(event) {
    event.preventDefault();

    const formulario = document.getElementById("formRegistrarEntrenamiento");
    const botonGuardar = formulario.querySelector('button[type="submit"]');

    try {
        const filas = document.querySelectorAll(
            "#ejerciciosEntrenamiento .ejercicio-entrenamiento"
        );

        if (filas.length === 0) {
            throw new Error("Añade al menos un ejercicio al entrenamiento.");
        }

        const ejerciciosRealizados = [];

        filas.forEach(fila => {
            const ejercicioId = fila.querySelector(
                ".seleccionEjercicioEntrenamiento"
            ).value;

            const series = fila.querySelector(".seriesEntrenamiento").value;
            const repeticiones = fila.querySelector(
                ".repeticionesEntrenamiento"
            ).value;
            const peso = fila.querySelector(".pesoEntrenamiento").value;

            if (!ejercicioId) {
                throw new Error("Selecciona un ejercicio en cada fila.");
            }

            if (series === "" || repeticiones === "" || peso === "") {
                throw new Error("Completa las series, repeticiones y peso.");
            }

            ejerciciosRealizados.push({
                ejercicioId: Number(ejercicioId),
                seriesRealizadas: Number(series),
                repeticionesRealizadas: Number(repeticiones),
                pesoUtilizado: Number(peso),
                completado: fila.querySelector(
                    ".ejercicioCompletado"
                ).checked
            });
        });

        const entrenamiento = {
            rutinaId: document.getElementById("rutinaSeleccionada").value
                ? Number(document.getElementById("rutinaSeleccionada").value)
                : null,

            fecha: document.getElementById("fechaEntrenamiento").value,

            horaInicio: document.getElementById("horaInicio").value || null,

            horaFin: document.getElementById("horaFin").value || null,

            ejerciciosRealizados: ejerciciosRealizados,

            observaciones: document.getElementById("observaciones").value.trim()
        };

        if (!entrenamiento.fecha) {
            throw new Error("Selecciona la fecha del entrenamiento.");
        }

        botonGuardar.disabled = true;
        botonGuardar.textContent = "Guardando entrenamiento...";

        const csrf = await obtenerCsrf();

        const respuesta = await fetch("/api/entrenamientos", {
            method: "POST",
            credentials: "same-origin",
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json",
                [csrf.headerName]: csrf.token
            },
            body: JSON.stringify(entrenamiento)
        });

        if (respuesta.status === 401) {
            window.location.href = "/index.html";
            return;
        }

        if (!respuesta.ok) {
            let mensaje = "No se pudo guardar el entrenamiento.";

            try {
                const error = await respuesta.json();
                mensaje = error.mensaje || error.message || mensaje;
            } catch (_) {
                // La respuesta no contiene JSON.
            }

            throw new Error(mensaje);
        }

        formulario.reset();

        document.getElementById("ejerciciosEntrenamiento").replaceChildren();

        const mensajeInicial = document.createElement("p");
        mensajeInicial.textContent =
            "Selecciona una rutina o añade ejercicios para comenzar.";
        document.getElementById("ejerciciosEntrenamiento")
            .appendChild(mensajeInicial);

        document.getElementById("fechaEntrenamiento").value = obtenerFechaLocal();

        mostrarMensajeEntrenamiento(
            "¡Entrenamiento guardado correctamente!",
            "text-success"
        );

    } catch (error) {
        console.error("Error al guardar entrenamiento:", error);

        mostrarMensajeEntrenamiento(
            error.message,
            "text-danger"
        );

    } finally {
        botonGuardar.disabled = false;
        botonGuardar.innerHTML =
            '<i class="fas fa-save"></i> Guardar entrenamiento';
    }
}

// seccion Progreso

function mostrarMensajeProgreso(mensaje, tipo = "text-danger") {
    const historial = document.getElementById("historialEntrenamientos");

    if (historial) {
        historial.innerHTML = `
            <p class="${tipo} text-center">${mensaje}</p>
        `;
    }
}

function obtenerInicioSemana(fecha) {
    const inicio = new Date(`${fecha}T00:00:00`);
    const dia = inicio.getDay();

    const diferencia = dia === 0 ? -6 : 1 - dia;

    inicio.setDate(inicio.getDate() + diferencia);

    return inicio;
}

function formatearFechaProgreso(fecha) {
    const anio = fecha.getFullYear();
    const mes = String(fecha.getMonth() + 1).padStart(2, "0");
    const dia = String(fecha.getDate()).padStart(2, "0");

    return `${anio}-${mes}-${dia}`;
}

async function cargarProgreso() {
    const fechaSeleccionada =
        document.getElementById("fechaConsultaProgreso").value;

    if (!fechaSeleccionada) {
        mostrarMensajeProgreso("Selecciona una fecha para consultar.");
        return;
    }

    try {
        const respuesta = await fetch("/api/entrenamientos", {
            method: "GET",
            credentials: "same-origin",
            headers: {
                "Accept": "application/json"
            }
        });

        if (respuesta.status === 401) {
            window.location.href = "/login.html";
            return;
        }

        if (!respuesta.ok) {
            throw new Error("No se pudieron cargar los entrenamientos.");
        }

        const todosLosEntrenamientos = await respuesta.json();

        const inicioSemana = obtenerInicioSemana(fechaSeleccionada);

        const finSemana = new Date(inicioSemana);
        finSemana.setDate(finSemana.getDate() + 6);

        const fechaInicio = formatearFechaProgreso(inicioSemana);
        const fechaFin = formatearFechaProgreso(finSemana);

        entrenamientosProgreso = todosLosEntrenamientos.filter(entrenamiento =>
            entrenamiento.fecha >= fechaInicio &&
            entrenamiento.fecha <= fechaFin
        );

        mostrarResumenProgreso(entrenamientosProgreso);
        mostrarHistorialProgreso(entrenamientosProgreso);
        actualizarGraficoRendimiento(entrenamientosProgreso);

    } catch (error) {
        console.error("Error al consultar progreso:", error);
        mostrarMensajeProgreso("Error al consultar tu progreso.");
    }
}

function mostrarResumenProgreso(lista) {
    let totalEjercicios = 0;
    let totalSeries = 0;
    let volumenTotal = 0;

    lista.forEach(entrenamiento => {
        const ejercicios = entrenamiento.ejerciciosRealizados || [];

        totalEjercicios += ejercicios.length;

        ejercicios.forEach(ejercicio => {
            const series = Number(ejercicio.seriesRealizadas) || 0;
            const repeticiones = Number(ejercicio.repeticionesRealizadas) || 0;
            const peso = Number(ejercicio.pesoUtilizado) || 0;

            totalSeries += series;
            volumenTotal += series * repeticiones * peso;
        });
    });

    document.getElementById("totalEntrenamientos").textContent =
        lista.length;

    document.getElementById("totalEjercicios").textContent =
        totalEjercicios;

    document.getElementById("totalSeries").textContent =
        totalSeries;

    document.getElementById("volumenTotal").textContent =
        volumenTotal.toLocaleString("es-ES", {
            maximumFractionDigits: 2
        }) + " kg";
}

function mostrarHistorialProgreso(lista) {
    const contenedor =
        document.getElementById("historialEntrenamientos");

    contenedor.replaceChildren();

    if (lista.length === 0) {
        contenedor.innerHTML = `
            <p class="text-center text-muted">
                No tienes entrenamientos registrados durante esta semana.
            </p>
        `;
        return;
    }

    const entrenamientosOrdenados = [...lista].sort((a, b) => {
        const fechaComparacion = b.fecha.localeCompare(a.fecha);

        if (fechaComparacion !== 0) return fechaComparacion;

        return (b.horaInicio || "").localeCompare(a.horaInicio || "");
    });

    entrenamientosOrdenados.forEach(entrenamiento => {
        const tarjeta = document.createElement("div");
        tarjeta.className = "card p-3 mb-3";

        const titulo = document.createElement("h5");
        titulo.textContent =
            entrenamiento.nombreRutina || "Entrenamiento libre";

        const fecha = document.createElement("p");
        fecha.textContent = `Fecha: ${entrenamiento.fecha}`;

        const duracion = document.createElement("p");
        duracion.textContent =
            `Duración: ${entrenamiento.duracionMinutos || 0} minutos`;

        const ejerciciosRealizados =
            entrenamiento.ejerciciosRealizados || [];

        const cantidad = document.createElement("p");
        cantidad.textContent =
            `Ejercicios realizados: ${ejerciciosRealizados.length}`;

        tarjeta.append(titulo, fecha, duracion, cantidad);

        ejerciciosRealizados.forEach(ejercicio => {
            const bloque = document.createElement("div");
            bloque.className = "border rounded p-2 mb-2";

            const nombre = document.createElement("h6");
            nombre.textContent = ejercicio.nombreEjercicio || "Ejercicio";

            bloque.appendChild(nombre);

            if (ejercicio.series && ejercicio.series.length > 0) {

                ejercicio.series.forEach(serie => {
                    const detalle = document.createElement("p");
                    detalle.className = "mb-1";

                    detalle.textContent =
                        `Serie ${serie.numeroSerie}: ` +
                        `${serie.repeticiones} repeticiones · ` +
                        `${serie.peso} kg · ` +
                        (serie.completada ? "Completada" : "No completada");

                    bloque.appendChild(detalle);
                });

            } else {
                const detalle = document.createElement("p");
                detalle.className = "mb-0";

                detalle.textContent =
                    `${ejercicio.seriesRealizadas || 0} series · ` +
                    `${ejercicio.repeticionesRealizadas || 0} repeticiones · ` +
                    `${ejercicio.pesoUtilizado || 0} kg`;

                bloque.appendChild(detalle);
            }

            tarjeta.appendChild(bloque);
        });

        if (entrenamiento.observaciones) {
            const observaciones = document.createElement("p");
            observaciones.textContent =
                `Observaciones: ${entrenamiento.observaciones}`;

            tarjeta.appendChild(observaciones);
        }

        contenedor.appendChild(tarjeta);
    });
}

function actualizarGraficoRendimiento(lista) {
    const canvas = document.getElementById("graficoRendimiento");

    const dias = ["Lunes", "Martes", "Miércoles",
                  "Jueves", "Viernes", "Sábado", "Domingo"];

    const cantidades = [0, 0, 0, 0, 0, 0, 0];

    lista.forEach(entrenamiento => {
        const fecha = new Date(`${entrenamiento.fecha}T00:00:00`);

        let indice = fecha.getDay() - 1;

        if (indice === -1) {
            indice = 6;
        }

        cantidades[indice]++;
    });

    if (graficoRendimiento) {
        graficoRendimiento.destroy();
    }

    graficoRendimiento = new Chart(canvas, {
        type: "bar",
        data: {
            labels: dias,
            datasets: [{
                label: "Entrenamientos por día",
                data: cantidades,
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        precision: 0
                    }
                }
            }
        }
    });
}

function configurarProgreso() {
    const fecha = document.getElementById("fechaConsultaProgreso");

    fecha.value = obtenerFechaLocal();

    document.getElementById("btnConsultarProgreso")
        .addEventListener("click", cargarProgreso);

    cargarProgreso();
}
