document.querySelectorAll(".selector-variante").forEach((formulario) => {
    const cantidad = formulario.elements.cantidad;
    const existencias = formulario.querySelector("[data-existencias]");
    const agregar = formulario.querySelector('button[type="submit"]');
    formulario.addEventListener("change", (evento) => {
        if (evento.target.name !== "talla") return;
        const disponibles = Number(evento.target.dataset.cantidad);
        cantidad.value = "1";
        cantidad.max = disponibles;
        cantidad.disabled = disponibles === 0;
        agregar.disabled = disponibles === 0;
        existencias.textContent = disponibles === 0 ? formulario.dataset.agotado
                : formulario.dataset.disponibles + ": " + disponibles;
    });
});

document.querySelectorAll("[data-inventario-editar]").forEach((formulario) => {
    const talla = formulario.elements.talla;
    const cantidad = formulario.elements.cantidad;
    talla.addEventListener("change", () => {
        cantidad.value = talla.selectedOptions[0].dataset.cantidad ?? "";
    });
});
