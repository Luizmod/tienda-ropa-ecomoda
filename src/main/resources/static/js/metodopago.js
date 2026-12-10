const formularioPago = document.querySelector("[data-metodo-pago]");

if (formularioPago) {
    const tipo = formularioPago.elements.tipo;
    const grupos = formularioPago.querySelectorAll("[data-tipo-pago]");

    function actualizarCamposPago() {
        grupos.forEach((grupo) => {
            const visible = grupo.dataset.tipoPago === tipo.value;
            grupo.hidden = !visible;
            grupo.disabled = !visible;
            grupo.querySelectorAll("input").forEach((campo) => {
                campo.required = visible;
            });
        });
    }

    tipo.addEventListener("change", actualizarCamposPago);
    window.addEventListener("pageshow", actualizarCamposPago);
    actualizarCamposPago();
}
