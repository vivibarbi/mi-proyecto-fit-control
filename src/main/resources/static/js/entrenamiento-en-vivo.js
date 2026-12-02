let rutinasEnVivo = [];
let ejerciciosCatalogoEnVivo = [];
let ejerciciosSesion = [];

let entrenamientoIniciado = false;

let intervaloDescanso = null;
let segundosRestantes = 0;

let contextoAudio = null;

let intervaloEntrenamiento = null;
let segundosEntrenamiento = 0;
let horaInicioEntrenamiento = null;
let horaFinEntrenamiento = null;

let entrenamientoGuardado = false;

// sonido temporizador
function prepararSonido() {

    const AudioContext = window.AudioContext || window.webkitAudioContext;

    if (!AudioContext) return;

    if (!contextoAudio) {
        contextoAudio = new AudioContext();
    }

    if (contextoAudio.state === "suspended") {
        contextoAudio.resume().catch(error => {
            console.warn("No se pudo activar el sonido:", error);
        });
    }
}

function reproducirSonidoFinDescanso() {

    if (!contextoAudio || contextoAudio.state !== "running") {
        return;
    }

    const oscilador = contextoAudio.createOscillator();
    const volumen = contextoAudio.createGain();

    oscilador.type = "sine";
    oscilador.frequency.value = 880;

    volumen.gain.setValueAtTime(0.3, contextoAudio.currentTime);
    volumen.gain.exponentialRampToValueAtTime(
        0.001,
        contextoAudio.currentTime + 0.7
    );

    oscilador.connect(volumen);
    volumen.connect(contextoAudio.destination);

    oscilador.start();
    oscilador.stop(contextoAudio.currentTime + 0.7);
}


async function reproducirTonoEnVivo(frecuencia, duracion) {

    if (!contextoAudio) return;

    try {
        if (contextoAudio.state === "suspended") {
            await contextoAudio.resume();
        }

        const oscilador = contextoAudio.createOscillator();
        const volumen = contextoAudio.createGain();

        oscilador.type = "sine";
        oscilador.frequency.value = frecuencia;

        volumen.gain.setValueAtTime(0.25, contextoAudio.currentTime);
        volumen.gain.exponentialRampToValueAtTime(
            0.001,
            contextoAudio.currentTime + duracion
        );

        oscilador.connect(volumen);
        volumen.connect(contextoAudio.destination);

        oscilador.start();
        oscilador.stop(contextoAudio.currentTime + duracion);

    } catch (error) {
        console.warn("No se pudo reproducir el sonido:", error);
    }
}



// TEMPORIZADOR DE DESCANSO
function actualizarPantallaDescanso() {

    const minutos = Math.floor(segundosRestantes / 60);
    const segundos = segundosRestantes % 60;

    document.getElementById("cronometroDescanso").textContent =
        `${String(minutos).padStart(2, "0")}:${String(segundos).padStart(2, "0")}`;

}


// Ajustar el descanso mientras está contando
function ajustarDescansoEnVivo(cambio) {

    if (intervaloDescanso === null) {
        mostrarMensajeEnVivo(
            "Primero inicia un descanso.",
            "warning"
        );
        return;
    }

    segundosRestantes = Math.max(0, segundosRestantes + cambio);

    if (segundosRestantes <= 0) {
        terminarDescansoEnVivo();
        return;
    }

    actualizarPantallaDescanso();
}


// Finalizar el descanso cuando llega a cero
function terminarDescansoEnVivo() {

    detenerDescanso();

    reproducirSonidoFinDescanso();

    document.getElementById("cronometroDescanso").textContent = "00:00";

    mostrarMensajeEnVivo(
        "¡Descanso terminado! Continúa con tu entrenamiento.",
        "success"
    );
}


// Saltar el descanso manualmente
function saltarDescansoEnVivo() {

    if (intervaloDescanso === null) {
        mostrarMensajeEnVivo(
            "No hay ningún descanso activo.",
            "info"
        );
        return;
    }

    detenerDescanso();

    mostrarMensajeEnVivo(
        "Descanso finalizado. ¡A continuar!",
        "success"
    );
}


function iniciarDescanso(duracion) {

    detenerDescanso();

    if (!Number.isInteger(duracion) || duracion < 1) {
        mostrarMensajeEnVivo(
            "Introduce un tiempo de descanso válido.",
            "warning"
        );
        return;
    }

    prepararSonido();

    segundosRestantes = duracion;
    actualizarPantallaDescanso();

    intervaloDescanso = setInterval(() => {

        segundosRestantes--;
        actualizarPantallaDescanso();

        if (segundosRestantes <= 0) {
            terminarDescansoEnVivo();
        }
    }, 1000);
}



function detenerDescanso() {

    if (intervaloDescanso !== null) {
        clearInterval(intervaloDescanso);
        intervaloDescanso = null;
    }
    segundosRestantes = 0;
    actualizarPantallaDescanso();

}



function configurarTemporizadorDescanso() {

    const botonIniciar = document.getElementById("btnIniciarDescanso");
    const botonDetener = document.getElementById("btnDetenerDescanso");

    // Iniciar descanso manualmente
    botonIniciar.addEventListener("click", () => {

        const duracion = Number(
            document.getElementById("descansoSeries").value
        );

        iniciarDescanso(duracion);
    });

    // Detener descanso
    botonDetener.addEventListener("click", () => {

        detenerDescanso();
        mostrarMensajeEnVivo(
            "Descanso detenido.",
            "info"
        );
    });

    // Restar 15 segundos
    document.getElementById("btnAjustarDescansoMenos")
        .addEventListener("click", () => {
            ajustarDescansoEnVivo(-15);
        });

    // Sumar 15 segundos
    document.getElementById("btnAjustarDescansoMas")
        .addEventListener("click", () => {
            ajustarDescansoEnVivo(15);
        });

    // Saltar descanso
    document.getElementById("btnSaltarDescanso")
        .addEventListener("click", saltarDescansoEnVivo);
}



// cronometro start - end

function actualizarPantallaEntrenamiento() {

    const horas = Math.floor(segundosEntrenamiento / 3600);
    const minutos = Math.floor((segundosEntrenamiento % 3600) / 60);
    const segundos = segundosEntrenamiento % 60;

    document.getElementById("cronometroEntrenamiento").textContent =
        `${String(horas).padStart(2, "0")}:` +
        `${String(minutos).padStart(2, "0")}:` +
        `${String(segundos).padStart(2, "0")}`;
}


function iniciarEntrenamientoEnVivo() {

    if (entrenamientoIniciado) return;

    if (ejerciciosSesion.length === 0) {
        mostrarMensajeEnVivo(
            "Selecciona una rutina o añade ejercicios antes de comenzar.",
            "warning"
        );
        return;
    }

    prepararSonido();

    entrenamientoIniciado = true;
    segundosEntrenamiento = 0;
    horaInicioEntrenamiento = new Date();
    horaFinEntrenamiento = null;

    actualizarPantallaEntrenamiento();

    intervaloEntrenamiento = setInterval(() => {
        segundosEntrenamiento++;
        actualizarPantallaEntrenamiento();
    }, 1000);

    document.getElementById("btnIniciarEntrenamiento").disabled = true;
    document.getElementById("btnFinalizarEntrenamiento").disabled = false;

    reproducirTonoEnVivo(660, 0.25);

    mostrarMensajeEnVivo(
        "¡Entrenamiento iniciado! ¡A darlo todo!",
        "success"
    );
}


async function finalizarEntrenamientoEnVivo() {

    if (!entrenamientoIniciado) return;

    if (intervaloEntrenamiento !== null) {
        clearInterval(intervaloEntrenamiento);
        intervaloEntrenamiento = null;
    }

    detenerDescanso();

    entrenamientoIniciado = false;
    horaFinEntrenamiento = new Date();

    document.querySelectorAll(
        "#ejerciciosEnVivo input, #ejerciciosEnVivo button, #rutinaEnVivo, #btnAgregarEjercicioEnVivo"
    ).forEach(elemento => {
        elemento.disabled = true;
    });

    document.getElementById("btnIniciarEntrenamiento").disabled = true;
    document.getElementById("btnFinalizarEntrenamiento").disabled = true;

    reproducirTonoEnVivo(440, 0.5);

    mostrarMensajeEnVivo(
        `¡Entrenamiento finalizado! Duración: ${document.getElementById("cronometroEntrenamiento").textContent}. Guardando...`,
        "info"
    );

    await guardarEntrenamientoEnVivo();
}


function configurarBotonesEntrenamiento() {
    document.getElementById("btnIniciarEntrenamiento")
        .addEventListener("click", iniciarEntrenamientoEnVivo);

    document.getElementById("btnFinalizarEntrenamiento")
        .addEventListener("click", async () => {
            if (entrenamientoIniciado) {
                await finalizarEntrenamientoEnVivo();
            } else if (horaFinEntrenamiento && !entrenamientoGuardado) {
                await guardarEntrenamientoEnVivo();
            }
        });
}



// AUTENTICACIÓN
async function obtenerCsrfEnVivo() {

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


async function comprobarUsuarioEnVivo() {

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


// CARGAR RUTINAS

async function cargarRutinasEnVivo() {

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
        throw new Error("No se pudieron cargar las rutinas");
    }

    rutinasEnVivo = await respuesta.json();

    const selector = document.getElementById("rutinaEnVivo");

    selector.innerHTML = '<option value="">Selecciona una rutina</option>';

    rutinasEnVivo
        .filter(rutina => rutina.activo !== false)
        .forEach(rutina => {

            const opcion = document.createElement("option");

            opcion.value = rutina.id;
            opcion.textContent = rutina.nombre;

            selector.appendChild(opcion);

        });
}



// CARGAR CATÁLOGO DE EJERCICIOS

async function cargarCatalogoEnVivo() {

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

    ejerciciosCatalogoEnVivo = await respuesta.json();

    console.log("EJERCICIOS DEL CATÁLOGO:", ejerciciosCatalogoEnVivo);
    console.log("TOTAL DE EJERCICIOS:", ejerciciosCatalogoEnVivo.length);
}



function llenarSelectorEjerciciosEnVivo() {

    const selector = document.getElementById("nuevoEjercicioEnVivo");

    selector.innerHTML = `<option value="">Selecciona un ejercicio</option>`;

    console.log("CATÁLOGO COMPLETO:", ejerciciosCatalogoEnVivo);

    ejerciciosCatalogoEnVivo
        .filter(ejercicio => ejercicio.activo !== false)
        .forEach(ejercicio => {

            const opcion = document.createElement("option");

            opcion.value = ejercicio.id;
            opcion.textContent =
                `${ejercicio.nombre} (${ejercicio.grupoMuscular || "General"})`;

            selector.appendChild(opcion);

            console.log("OPCIONES DEL SELECTOR:", selector.options.length);
            console.log("EJERCICIOS VISIBLES:", selector.innerHTML);

        });

}


function configurarAgregarEjercicioEnVivo() {

    const selector = document.getElementById("nuevoEjercicioEnVivo");

    const boton = document.getElementById("btnAgregarEjercicioEnVivo");

    boton.addEventListener("click", () => {

        const ejercicioId = selector.value;

        if (!ejercicioId) {
            mostrarMensajeEnVivo(
                "Selecciona un ejercicio del catálogo.",
                "warning"
            );
            return;
        }

        const ejercicioCatalogo = ejerciciosCatalogoEnVivo.find(
            ejercicio => String(ejercicio.id) === String(ejercicioId)
        );

        if (!ejercicioCatalogo) {
            mostrarMensajeEnVivo(
                "No se encontró el ejercicio seleccionado.",
                "danger"
            );
            return;
        }

        ejerciciosSesion.push({

            ejercicioId: ejercicioCatalogo.id,
            nombre: ejercicioCatalogo.nombre,
            series: [
                {
                    peso: 0,
                    repeticiones: 10,
                    completada: false
                }
            ],

            descanso: 90

        });

        mostrarEjerciciosEnVivo();

        selector.value = "";

        mostrarMensajeEnVivo(
            "Ejercicio añadido a la sesión.",
            "success"
        );

    });

}



// SELECCIONAR RUTINA

function configurarSelectorRutinaEnVivo() {

    const selector = document.getElementById("rutinaEnVivo");

    selector.addEventListener("change", () => {

        if (entrenamientoIniciado) {
            mostrarMensajeEnVivo(
                "No puedes cambiar la rutina durante una sesión activa.",
                "warning"
            );

            selector.value = "";
            return;
        }

        const rutina = rutinasEnVivo.find(
            r => String(r.id) === selector.value
        );

        if (!rutina) {
            ejerciciosSesion = [];
            mostrarEjerciciosEnVivo();
            return;
        }

        console.log("RUTINA SELECCIONADA:", rutina);
        console.log("EJERCICIOS DE LA RUTINA:", rutina.ejercicios);

        ejerciciosSesion = rutina.ejercicios.map(item => {

            const ejercicio = ejerciciosCatalogoEnVivo.find(
                e => e.id === item.ejercicioId
            );

            return {
                ejercicioId: item.ejercicioId,
                nombre: ejercicio
                    ? ejercicio.nombre
                    : "Ejercicio no encontrado",

                series: Array.from(
                    { length: item.series },
                    () => ({
                        repeticiones: item.repeticiones,
                        peso: item.peso,
                        completada: false
                    })
                ),

                descanso: item.descanso
            };

        });

        mostrarEjerciciosEnVivo();

        mostrarMensajeEnVivo(
            "Rutina cargada correctamente.",
            "success"
        );

    });

}



// MOSTRAR EJERCICIOS


function mostrarEjerciciosEnVivo() {

    console.log("MOSTRAR EJERCICIOS EN VIVO", ejerciciosSesion);
    const contenedor = document.getElementById("ejerciciosEnVivo");

    contenedor.innerHTML = "";

    if (ejerciciosSesion.length === 0) {

        contenedor.textContent = "Selecciona una rutina para cargar sus ejercicios.";
        return;
    }

    ejerciciosSesion.forEach((ejercicio, indice) => {

        const tarjeta = document.createElement("div");
        tarjeta.className = "card p-3 mb-4";

        const cabecera = document.createElement("div");
        cabecera.className =
            "d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3";

        const titulo = document.createElement("h5");
        titulo.textContent = `${indice + 1}. ${ejercicio.nombre}`;

        const eliminarEjercicio = document.createElement("button");
        eliminarEjercicio.type = "button";
        eliminarEjercicio.className = "btn btn-outline-danger btn-sm";
        eliminarEjercicio.textContent = "Eliminar ejercicio";

        eliminarEjercicio.addEventListener("click", () => {

            ejerciciosSesion.splice(indice, 1);
            mostrarEjerciciosEnVivo();

        });

        cabecera.append(titulo, eliminarEjercicio);
        tarjeta.appendChild(cabecera);


    // Tiempo de descanso del ejercicio
        const contenedorDescanso = document.createElement("div");
        contenedorDescanso.className = "mb-3";

        const etiquetaDescanso = document.createElement("label");
        etiquetaDescanso.className = "form-label fw-bold";
        etiquetaDescanso.textContent = "Descanso entre series (segundos)";

        const inputDescanso = document.createElement("input");
        inputDescanso.type = "number";
        inputDescanso.min = "0";
        inputDescanso.step = "1";
        inputDescanso.className = "form-control";
        inputDescanso.style.maxWidth = "150px";

        // Recupera el descanso de la rutina
        inputDescanso.value = ejercicio.descanso ?? 60;

        inputDescanso.addEventListener("change", () => {
            const valor = Number(inputDescanso.value);

            if (!Number.isInteger(valor) || valor < 0) {
                inputDescanso.value = ejercicio.descanso ?? 60;
                return;
            }
            // Solo modifica el ejercicio de esta sesión
            ejercicio.descanso = valor;
        });

        contenedorDescanso.append(
            etiquetaDescanso,
            inputDescanso
        );

        tarjeta.appendChild(contenedorDescanso);

        ejercicio.series.forEach((serie, numero) => {

            const fila = document.createElement("div");
            fila.className =
                "d-flex align-items-center gap-2 flex-wrap mb-3 p-2 border rounded";

            const etiqueta = document.createElement("strong");
            etiqueta.textContent = `Serie ${numero + 1}`;

            const peso = document.createElement("input");
            peso.type = "number";
            peso.min = "0";
            peso.step = "0.5";
            peso.value = serie.peso;
            peso.className = "form-control";
            peso.style.maxWidth = "90px";
            peso.setAttribute("aria-label", "Peso en kilogramos");

            peso.addEventListener("change", () => {

                const valor = Number(peso.value);
                if (!Number.isFinite(valor) || valor < 0) {
                    peso.value = serie.peso;
                    return;
                }

                serie.peso = valor;

            });

            const repeticiones = document.createElement("input");
            repeticiones.type = "number";
            repeticiones.min = "1";
            repeticiones.step = "1";
            repeticiones.value = serie.repeticiones;
            repeticiones.className = "form-control";
            repeticiones.style.maxWidth = "90px";
            repeticiones.setAttribute("aria-label", "Repeticiones");

            repeticiones.addEventListener("change", () => {

                const valor = Number(repeticiones.value);

                if (!Number.isInteger(valor) || valor < 1) {
                    repeticiones.value = serie.repeticiones;
                    return;
                }

                serie.repeticiones = valor;

            });

            const completada = document.createElement("input");
            completada.type = "checkbox";
            completada.className = "form-check-input";
            completada.checked = serie.completada;

            
            completada.addEventListener("change", () => {

                serie.completada = completada.checked;

                if (serie.completada) {

                    const descanso = Number(ejercicio.descanso ?? 60);
                    if (descanso > 0) {
                        iniciarDescanso(descanso);

                        mostrarMensajeEnVivo(
                            `Serie completada. Descansa ${descanso} segundos.`,
                            "info"
                        );
                    } else {
                        detenerDescanso();

                        mostrarMensajeEnVivo(
                            "Serie completada. Puedes continuar.",
                            "success"
                        );
                    }

                } else {
                    detenerDescanso();

                    mostrarMensajeEnVivo(
                        "Serie desmarcada.",
                        "info"
                    );
                }
            });

            const textoCompletada = document.createElement("span");
            textoCompletada.textContent = "Completada";

            const eliminarSerie = document.createElement("button");
            eliminarSerie.type = "button";
            eliminarSerie.className = "btn btn-outline-danger btn-sm";
            eliminarSerie.textContent = "Quitar";

            eliminarSerie.addEventListener("click", () => {

                ejercicio.series.splice(numero, 1);
                mostrarEjerciciosEnVivo();

            });

            fila.append(
                etiqueta,
                peso,
                document.createTextNode("kg"),
                repeticiones,
                document.createTextNode("reps"),
                completada,
                textoCompletada,
                eliminarSerie
            );

            tarjeta.appendChild(fila);

        });

        const agregarSerie = document.createElement("button");

        agregarSerie.type = "button";
        agregarSerie.className = "btn btn-outline-primary btn-sm";
        agregarSerie.textContent = "+ Añadir serie";

        agregarSerie.addEventListener("click", () => {

            const ultimaSerie = ejercicio.series[
                ejercicio.series.length - 1
            ];

            ejercicio.series.push({
                peso: ultimaSerie ? ultimaSerie.peso : 0,
                repeticiones: ultimaSerie ? ultimaSerie.repeticiones : 1,
                completada: false
            });

            mostrarEjerciciosEnVivo();

        });

        tarjeta.appendChild(agregarSerie);

        contenedor.appendChild(tarjeta);

    });

}



// MENSAJES

function mostrarMensajeEnVivo(mensaje, tipo) {

    const contenedor =
        document.getElementById("mensajeEntrenamientoEnVivo");

    contenedor.className = `alert alert-${tipo}`;
    contenedor.textContent = mensaje;

}

// guardar entrenamiento en vivo

function obtenerFechaLocalEnVivo(fecha) {
    const anio = fecha.getFullYear();
    const mes = String(fecha.getMonth() + 1).padStart(2, "0");
    const dia = String(fecha.getDate()).padStart(2, "0");

    return `${anio}-${mes}-${dia}`;
}

function obtenerHoraLocalEnVivo(fecha) {
    return [
        String(fecha.getHours()).padStart(2, "0"),
        String(fecha.getMinutes()).padStart(2, "0"),
        String(fecha.getSeconds()).padStart(2, "0")
    ].join(":");
}

async function guardarEntrenamientoEnVivo() {
    if (entrenamientoGuardado) {
        return;
    }

    try {
        const respuestaCsrf = await fetch("/api/auth/csrf");

        if (!respuestaCsrf.ok) {
            throw new Error("No se pudo obtener el token de seguridad.");
        }

        const csrf = await respuestaCsrf.json();

        const selectorRutina = document.getElementById("rutinaEnVivo");
        const rutinaId = selectorRutina?.value;

        const ejerciciosRealizados = ejerciciosSesion.map(ejercicio => ({
            ejercicioId: ejercicio.ejercicioId,

            series: ejercicio.series.map((serie, indice) => ({
                numeroSerie: indice + 1,
                repeticiones: Number(serie.repeticiones),
                peso: Number(serie.peso),
                completada: Boolean(serie.completada)
            }))
        }));

        const datosEntrenamiento = {
            rutinaId: rutinaId ? Number(rutinaId) : null,
            fecha: obtenerFechaLocalEnVivo(horaInicioEntrenamiento),
            horaInicio: obtenerHoraLocalEnVivo(horaInicioEntrenamiento),
            horaFin: obtenerHoraLocalEnVivo(horaFinEntrenamiento),
            duracionMinutos: Math.floor(segundosEntrenamiento / 60),
            observaciones: "",
            ejerciciosRealizados: ejerciciosRealizados
        };

        const respuesta = await fetch("/api/entrenamientos", {
            method: "POST",
            credentials: "same-origin",
            headers: {
                "Content-Type": "application/json",
                [csrf.headerName]: csrf.token
            },
            body: JSON.stringify(datosEntrenamiento)
        });

        const resultado = await respuesta.json().catch(() => null);

        if (respuesta.status === 401 || respuesta.status === 403) {
            throw new Error("Tu sesión ha expirado o no tienes permiso para guardar.");
        }

        if (!respuesta.ok) {
            throw new Error(
                resultado?.mensaje ||
                resultado?.message ||
                "No se pudo guardar el entrenamiento."
            );
        }

        entrenamientoGuardado = true;

        mostrarMensajeEnVivo(
            "¡Entrenamiento guardado correctamente! Volviendo al panel...",
            "success"
        );

        console.log("Entrenamiento guardado:", resultado);

        setTimeout(() => {
            window.location.href = "/entrenamiento.html";
        }, 1200);

    } catch (error) {
        console.error("Error al guardar el entrenamiento:", error);

        mostrarMensajeEnVivo(
            error.message || "Ocurrió un error al guardar el entrenamiento.",
            "danger"
        );
    }
}


// INICIALIZACIÓN

document.addEventListener("DOMContentLoaded", async () => {

    try {

        const usuario = await comprobarUsuarioEnVivo();

        if (!usuario) return;

        await cargarCatalogoEnVivo();
        await cargarRutinasEnVivo();

        llenarSelectorEjerciciosEnVivo();

        configurarSelectorRutinaEnVivo();
        configurarAgregarEjercicioEnVivo();

        configurarTemporizadorDescanso();

        configurarBotonesEntrenamiento();

    } catch (error) {

        console.error(error);

        mostrarMensajeEnVivo(
            "No se pudo inicializar el entrenamiento en vivo.",
            "danger"
        );

    }

});