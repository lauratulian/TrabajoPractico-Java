// Buscador, filtro (Activos / Dados de baja / Todos) y paginación de las listas del admin.
// Todo pasa en el navegador: no vuelve a consultar al servidor.
var POR_PAGINA = 15;

document.querySelectorAll('[data-lista]').forEach(function (bloque) {
    var tabla = document.getElementById(bloque.dataset.lista);
    var buscador = bloque.querySelector('.buscador');
    var botones = bloque.querySelectorAll('.segmentado button');
    var vacio = document.getElementById(bloque.dataset.lista + 'Vacio');
    var paginador = bloque.querySelector('.paginador');
    var estado = 'activo';
    var pagina = 1;

    function aplicar() {
        var texto = buscador ? buscador.value.trim().toLowerCase() : '';
        var coinciden = [];
        tabla.querySelectorAll('[data-buscar]').forEach(function (fila) {
            var ok = fila.dataset.buscar.indexOf(texto) !== -1
                  && (estado === 'todos' || fila.dataset.estado === estado);
            fila.classList.add('d-none');
            if (ok) { coinciden.push(fila); }
        });

        var paginas = Math.max(1, Math.ceil(coinciden.length / POR_PAGINA));
        pagina = Math.min(pagina, paginas);
        var desde = (pagina - 1) * POR_PAGINA;
        coinciden.slice(desde, desde + POR_PAGINA).forEach(function (f) { f.classList.remove('d-none'); });

        if (vacio) { vacio.classList.toggle('d-none', coinciden.length > 0); }
        if (paginador) { dibujarPaginador(coinciden.length, paginas, desde); }
    }

    function dibujarPaginador(total, paginas, desde) {
        paginador.innerHTML = '';
        paginador.classList.toggle('d-none', total <= POR_PAGINA);
        if (total <= POR_PAGINA) { return; }

        var info = document.createElement('span');
        info.className = 'paginador-info';
        info.textContent = (desde + 1) + '–' + Math.min(desde + POR_PAGINA, total) + ' de ' + total;
        paginador.appendChild(info);

        var nav = document.createElement('div');
        nav.className = 'paginador-botones';
        nav.appendChild(boton('‹', pagina - 1, pagina === 1, 'Página anterior'));
        for (var i = 1; i <= paginas; i++) {
            var b = boton(String(i), i, false, 'Página ' + i);
            if (i === pagina) { b.setAttribute('aria-current', 'page'); }
            nav.appendChild(b);
        }
        nav.appendChild(boton('›', pagina + 1, pagina === paginas, 'Página siguiente'));
        paginador.appendChild(nav);
    }

    function boton(texto, destino, deshabilitado, etiqueta) {
        var b = document.createElement('button');
        b.type = 'button';
        b.textContent = texto;
        b.disabled = deshabilitado;
        b.setAttribute('aria-label', etiqueta);
        b.addEventListener('click', function () {
            pagina = destino;
            aplicar();
            bloque.scrollIntoView({ block: 'start' });
        });
        return b;
    }

    botones.forEach(function (b) {
        b.addEventListener('click', function () {
            botones.forEach(function (o) { o.setAttribute('aria-pressed', 'false'); });
            b.setAttribute('aria-pressed', 'true');
            estado = b.dataset.estado;
            pagina = 1;
            aplicar();
        });
    });
    if (buscador) {
        buscador.addEventListener('input', function () { pagina = 1; aplicar(); });
    }

    // Si se está editando una fila, arrancar en su estado y en su página
    var editada = tabla.querySelector('.fila-edicion');
    if (editada) {
        estado = editada.dataset.estado;
        botones.forEach(function (o) { o.setAttribute('aria-pressed', String(o.dataset.estado === estado)); });
        var filas = Array.prototype.filter.call(tabla.querySelectorAll('[data-buscar]'),
                function (f) { return f.dataset.estado === estado; });
        pagina = Math.floor(filas.indexOf(editada) / POR_PAGINA) + 1;
    }
    aplicar();
});
