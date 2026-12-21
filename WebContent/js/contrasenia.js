// Muestra en vivo qué requisitos cumple la contraseña nueva..
document.querySelectorAll('input[data-politica]').forEach(function (campo) {
    var lista = document.getElementById(campo.dataset.politica);
    var reglas = {
        largo:  function (v) { return v.length >= 8 && v.length <= 64; },
        letra:  function (v) { return /\p{L}/u.test(v); },
        numero: function (v) { return /\d/.test(v); }
    };

    function revisar() {
        var valor = campo.value;
        var cumpleTodo = true;
        lista.querySelectorAll('[data-regla]').forEach(function (item) {
            var ok = reglas[item.dataset.regla](valor);
            item.classList.toggle('cumple', ok);
            if (!ok) { cumpleTodo = false; }
        });
        // Si no cumple, el navegador no deja enviar el formulario
        campo.setCustomValidity(cumpleTodo ? '' : 'La contraseña no cumple los requisitos.');
    }

    campo.addEventListener('input', revisar);
    revisar();
});