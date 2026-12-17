'use strict';
const GENRES = ['FICTION','NON_FICTION','MYSTERY','FANTASY','SCIENCE_FICTION','BIOGRAPHY','HISTORY','ROMANCE','THRILLER','EPIC_FANTASY','MAGICAL_REALISM','SELF_HELP','DYSTOPIAN'];
const $ = (s, r = document) => r.querySelector(s);
const esc = v => String(v ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const fdate = d => d ? new Date(d).toLocaleDateString() : '—';
const S = {
    token: localStorage.getItem('lib_token'),
    user: localStorage.getItem('lib_user'),
    roles: JSON.parse(localStorage.getItem('lib_roles') || '[]'),
    uid: localStorage.getItem('lib_uid')
};
const isAdmin = () => S.roles.includes('ROLE_ADMIN');

/* ---------- API ---------- */
async function api(path, { method = 'GET', body, auth = true } = {}) {
    const headers = {};
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    if (auth && S.token) headers.Authorization = 'Bearer ' + S.token;
    let r;
    try { r = await fetch(path, { method, headers, body: body !== undefined ? JSON.stringify(body) : undefined }); }
    catch { throw new Error('No se pudo conectar con el servidor.'); }
    const t = await r.text();
    let d = null;
    if (t) { try { d = JSON.parse(t); } catch { d = t; } }
    if (r.status === 401 && auth) { logout(); throw new Error('Tu sesión expiró. Inicia sesión de nuevo.'); }
    if (!r.ok) {
        const e = new Error(typeof d === 'string' ? d : (d && (d.message || d.error)) || 'Error ' + r.status);
        e.status = r.status;
        e.details = d && d.details;
        throw e;
    }
    return d;
}
// Los listados vacíos devuelven 404 o 204: se tratan como lista vacía.
async function list(path) {
    try { return (await api(path)) || []; }
    catch (e) { if (e.status === 404) return []; throw e; }
}

/* ---------- UI helpers ---------- */
let toastT;
function toast(msg, bad) {
    const t = $('#toast');
    t.textContent = msg;
    t.className = 'show' + (bad ? ' bad' : '');
    clearTimeout(toastT);
    toastT = setTimeout(() => t.className = '', 3200);
}
const errText = e => e.message + (e.details ? ' — ' + e.details.map(d => d.field + ': ' + d.message).join('; ') : '');

function table(cols, rows, cls) {
    if (!rows.length) return '<p class="muted empty">No hay resultados.</p>';
    return `<div class="wrap"><table><thead><tr>${cols.map(c => `<th>${c[0]}</th>`).join('')}</tr></thead><tbody>` +
        rows.map(r => `<tr class="${cls ? cls(r) : ''}">${cols.map(c => c[1](r)).map(v => v.startsWith('<td') ? v : `<td>${v}</td>`).join('')}</tr>`).join('') +
        '</tbody></table></div>';
}
const btn = (a, id, label, extra = '') => `<button class="sm ${extra}" data-a="${a}" data-id="${id}">${label}</button>`;
function onAction(map) {
    $('#view').onclick = e => {
        const b = e.target.closest('[data-a]');
        if (b && map[b.dataset.a]) map[b.dataset.a](b.dataset.id);
    };
}

// fields: {n, l, t:'text|number|password|textarea|select', o:[valor | [valor,etiqueta]], r:required, ph}
function modal(title, fields, vals, submit) {
    const d = $('#dlg');
    const input = f => {
        const v = vals[f.n] ?? '';
        if (f.t === 'select')
            return `<select name="${f.n}">${f.o.map(o => { const [val, lab] = Array.isArray(o) ? o : [o, o]; return `<option value="${esc(val)}" ${String(val) === String(v) ? 'selected' : ''}>${esc(lab)}</option>`; }).join('')}</select>`;
        if (f.t === 'textarea')
            return `<textarea name="${f.n}" placeholder="${esc(f.ph || '')}" ${f.r ? 'required' : ''}>${esc(v)}</textarea>`;
        return `<input name="${f.n}" type="${f.t || 'text'}" value="${esc(v)}" placeholder="${esc(f.ph || '')}" ${f.r ? 'required' : ''} ${f.t === 'number' ? 'min="1"' : ''}>`;
    };
    d.innerHTML = `<form><h3>${esc(title)}</h3>${fields.map(f => `<label>${f.l}${input(f)}</label>`).join('')}
    <p class="err" id="ferr"></p><div class="row"><button type="button" class="ghost" id="cx">Cancelar</button><button class="pri">Guardar</button></div></form>`;
    $('#cx', d).onclick = () => d.close();
    $('form', d).onsubmit = async e => {
        e.preventDefault();
        try {
            await submit(Object.fromEntries(new FormData(e.target)));
            d.close();
        } catch (err) { $('#ferr', d).textContent = errText(err); }
    };
    d.showModal();
}
const num = v => v === '' || v == null ? undefined : Number(v);
const myId = () => S.uid || '';

/* ---------- Sesión ---------- */
function logout() {
    ['lib_token', 'lib_user', 'lib_roles', 'lib_uid'].forEach(k => localStorage.removeItem(k));
    S.token = S.user = S.uid = null; S.roles = [];
    location.hash = '#/login';
    router();
}
async function viewLogin() {
    $('#view').innerHTML = `<div class="panel auth"><h2>Library</h2><p class="muted" id="sub"></p>
    <form id="lf"><label>Email<input name="username" type="text" required placeholder="admin@library.com" autocomplete="username"></label>
    <label>Contraseña<input name="password" type="password" required minlength="5" autocomplete="current-password"></label>
    <p class="err" id="e"></p><button class="pri" id="go"></button></form>
    <p class="sw muted" id="sw"></p></div>`;
    let reg = false;
    const draw = () => {
        $('#sub').textContent = reg ? 'Crea tu cuenta.' : 'Inicia sesión para continuar.';
        $('#go').textContent = reg ? 'Crear cuenta' : 'Iniciar sesión';
        $('#lf label').firstChild.textContent = reg ? 'Nombre de usuario' : 'Email';
        $('#lf input').placeholder = reg ? 'leo' : 'admin@library.com';
        $('#sw').innerHTML = reg ? '¿Ya tienes cuenta? <a id="t">Inicia sesión</a>' : '¿No tienes cuenta? <a id="t">Regístrate</a>';
        $('#t').onclick = () => { reg = !reg; $('#e').textContent = ''; draw(); };
    };
    draw();
    $('#lf').onsubmit = async e => {
        e.preventDefault();
        const f = Object.fromEntries(new FormData(e.target));
        $('#e').textContent = '';
        try {
            if (reg) {
                const u = await api('/users', { method: 'POST', body: f, auth: false });
                localStorage.setItem('lib_id_' + u.username, u.id);
                reg = false; draw();
                $('#lf input').value = u.username + '@gmail.com';
                toast('Cuenta creada. Inicia sesión con ' + u.username + '@gmail.com');
            } else {
                const r = await api('/signing', { method: 'POST', body: f, auth: false });
                S.token = r.token; S.user = r.username; S.roles = r.roles || [];
                S.uid = localStorage.getItem('lib_id_' + r.username);
                localStorage.setItem('lib_token', S.token);
                localStorage.setItem('lib_user', S.user);
                localStorage.setItem('lib_roles', JSON.stringify(S.roles));
                if (isAdmin()) {
                    try { const u = (await api('/users')).find(x => x.username === r.username); if (u) S.uid = u.id; } catch {}
                }
                if (S.uid) localStorage.setItem('lib_uid', S.uid);
                location.hash = '#/books';
            }
        } catch (err) {
            $('#e').textContent = err.status === 401 ? 'Email o contraseña incorrectos.' : errText(err);
        }
    };
}

/* ---------- Libros ---------- */
async function viewBooks() {
    const authors = isAdmin() ? await list('/authors') : [];
    $('#view').innerHTML = `<div class="bar"><h2>Libros</h2><div class="tools">
    <input id="q" placeholder="Buscar por título"><select id="flt"><option value="">Todos</option>
    <option value="isAvailable">Disponibles</option><option value="isNotAvailable">Agotados</option>
    ${GENRES.map(g => `<option value="gender/${g}">${g}</option>`).join('')}</select>
    ${isAdmin() ? '<button class="pri" id="new">Nuevo libro</button>' : ''}</div></div><div id="out"></div>`;
    let rows = [];
    const draw = () => {
        const q = $('#q').value.toLowerCase();
        const data = rows.filter(b => b.title.toLowerCase().includes(q));
        $('#out').innerHTML = table([
            ['ID', b => b.id], ['Título', b => `<td class="wrapt">${esc(b.title)}</td>`],
            ['Autor', b => esc(b.authorName)], ['Género', b => esc(b.gender)],
            ['Copias', b => `${b.availableCopies} / ${b.totalCopies}`],
            ['Estado', b => `<span class="badge ${b.available ? 'ok' : 'bad'}">${b.available ? 'Disponible' : 'Agotado'}</span>`],
            ['', b => `<td class="act">${btn('loan', b.id, 'Prestar')}${isAdmin() ? btn('edit', b.id, 'Editar') + btn('del', b.id, 'Eliminar', 'danger') : ''}</td>`]
        ], data, b => b.available ? 's-ok' : 's-bad');
    };
    const load = async () => {
        try { rows = await list('/books' + ($('#flt').value ? '/' + $('#flt').value : '')); }
        catch (e) { toast(e.message, 1); rows = []; }
        draw();
    };
    $('#q').oninput = draw; $('#flt').onchange = load;
    const find = id => rows.find(b => b.id == id);
    const bookFields = [
        { n: 'title', l: 'Título', r: 1 },
        { n: 'gender', l: 'Género', t: 'select', o: GENRES },
        { n: 'yearOfPublication', l: 'Año de publicación', t: 'number', r: 1 },
        { n: 'editorial', l: 'Editorial', r: 1 }
    ];
    if ($('#new')) $('#new').onclick = () => {
        if (!authors.length) return toast('Primero crea un autor.', 1);
        modal('Nuevo libro', [
            bookFields[0], { n: 'authorId', l: 'Autor', t: 'select', o: authors.map(a => [a.id, a.name]) },
            bookFields[1], { n: 'stock', l: 'Copias', t: 'number', r: 1 }, bookFields[2], bookFields[3]
        ], { stock: 1 }, async f => {
            await api('/books', { method: 'POST', body: { ...f, authorId: num(f.authorId), stock: num(f.stock), yearOfPublication: num(f.yearOfPublication) } });
            toast('Libro creado.'); load();
        });
    };
    onAction({
        loan: id => modal('Prestar libro', [
            { n: 'idUser', l: 'ID del usuario', t: 'number', r: 1 }, { n: 'stock', l: 'Copias', t: 'number', r: 1 }
        ], { idUser: myId(), stock: 1 }, async f => {
            await api('/loans', { method: 'POST', body: { bookId: Number(id), idUser: num(f.idUser), stock: num(f.stock) } });
            toast('Préstamo creado.'); load();
        }),
        edit: id => modal('Editar libro (deja vacío lo que no cambia)', bookFields.map(f => ({ ...f, r: 0 })),
            { title: find(id).title, gender: find(id).gender }, async f => {
                const body = {};
                for (const k in f) if (f[k] !== '') body[k] = k === 'yearOfPublication' ? Number(f[k]) : f[k];
                await api('/books/' + id, { method: 'PATCH', body });
                toast('Libro actualizado.'); load();
            }),
        del: async id => {
            if (!confirm('¿Eliminar este libro?')) return;
            try { await api('/books/' + id, { method: 'DELETE' }); toast('Libro eliminado.'); load(); }
            catch (e) { toast(errText(e), 1); }
        }
    });
    load();
}

/* ---------- Autores ---------- */
async function viewAuthors() {
    $('#view').innerHTML = `<div class="bar"><h2>Autores</h2><div class="tools">
    ${isAdmin() ? '<button class="pri" id="new">Nuevo autor</button>' : ''}</div></div><div id="out"></div>`;
    let rows = [];
    const fields = [
        { n: 'name', l: 'Nombre', r: 1 }, { n: 'nationality', l: 'Nacionalidad', r: 1 },
        { n: 'biography', l: 'Biografía', t: 'textarea', r: 1 }
    ];
    const draw = () => $('#out').innerHTML = table([
        ['ID', a => a.id], ['Nombre', a => esc(a.name)], ['Nacionalidad', a => esc(a.nationality)],
        ['Biografía', a => `<td class="wrapt">${esc(a.biography)}</td>`],
        ...(isAdmin() ? [['', a => `<td class="act">${btn('edit', a.id, 'Editar')}${btn('del', a.id, 'Eliminar', 'danger')}</td>`]] : [])
    ], rows);
    const load = async () => { try { rows = await list('/authors'); } catch (e) { toast(e.message, 1); } draw(); };
    if ($('#new')) $('#new').onclick = () => modal('Nuevo autor', fields, {}, async f => {
        await api('/authors', { method: 'POST', body: f }); toast('Autor creado.'); load();
    });
    onAction({
        edit: id => modal('Editar autor', fields, rows.find(a => a.id == id), async f => {
            await api('/authors/' + id, { method: 'PUT', body: f }); toast('Autor actualizado.'); load();
        }),
        del: async id => {
            if (!confirm('¿Eliminar este autor?')) return;
            try { await api('/authors/' + id, { method: 'DELETE' }); toast('Autor eliminado.'); load(); }
            catch (e) { toast(errText(e), 1); }
        }
    });
    load();
}

/* ---------- Préstamos ---------- */
async function viewLoans() {
    $('#view').innerHTML = `<div class="bar"><h2>Préstamos</h2><div class="tools">
    <button class="pri" id="n1">Nuevo préstamo</button><button id="n2">Préstamo múltiple</button><button id="r2">Devolver varios</button></div></div>
    <div class="panel"><div class="tools">
      <input id="uid" type="number" min="1" placeholder="ID de usuario" value="${esc(myId())}"><button id="bu">Ver préstamos del usuario</button>
      <input id="lid" type="number" min="1" placeholder="ID de préstamo"><button id="bl">Buscar préstamo</button>
    </div></div><div id="out"><p class="muted empty">Indica un ID de usuario o de préstamo para ver resultados.</p></div>`;
    let rows = [];
    const draw = () => $('#out').innerHTML = table([
        ['ID', l => l.id], ['Libro', l => esc(l.book.title)], ['Usuario', l => esc(l.user.name)], ['Copias', l => l.stock],
        ['Préstamo', l => fdate(l.loanDate)], ['Vence', l => fdate(l.returnDate)],
        ['Estado', l => l.returned ? '<span class="badge ok">Devuelto</span>' : late(l) ? '<span class="badge bad">Vencido</span>' : '<span class="badge warn">Activo</span>'],
        ['', l => l.returned ? '' : `<td>${btn('ret', l.id, 'Devolver')}</td>`]
    ], rows, l => l.returned ? 's-ok' : late(l) ? 's-bad' : 's-warn');
    const late = l => !l.returned && new Date(l.returnDate) < new Date();
    const byUser = async () => {
        const id = $('#uid').value; if (!id) return;
        try { rows = await list('/loans/getLoansByUserId/' + id); } catch (e) { toast(errText(e), 1); rows = []; }
        draw();
    };
    $('#bu').onclick = byUser;
    $('#bl').onclick = async () => {
        const id = $('#lid').value; if (!id) return;
        try { rows = [await api('/loans/' + id)]; } catch (e) { toast(errText(e), 1); rows = []; }
        draw();
    };
    const refresh = () => { if ($('#uid').value) byUser(); };
    $('#n1').onclick = () => modal('Nuevo préstamo', [
        { n: 'idUser', l: 'ID del usuario', t: 'number', r: 1 }, { n: 'bookId', l: 'ID del libro', t: 'number', r: 1 },
        { n: 'stock', l: 'Copias', t: 'number', r: 1 }
    ], { idUser: myId(), stock: 1 }, async f => {
        await api('/loans', { method: 'POST', body: { idUser: num(f.idUser), bookId: num(f.bookId), stock: num(f.stock) } });
        toast('Préstamo creado.'); refresh();
    });
    $('#n2').onclick = () => modal('Préstamo múltiple', [
        { n: 'idUser', l: 'ID del usuario', t: 'number', r: 1 },
        { n: 'items', l: 'Libros (uno por línea: idLibro,copias)', t: 'textarea', r: 1, ph: '1,2\n3,1' }
    ], { idUser: myId() }, async f => {
        const bookIds = f.items.split('\n').map(s => s.trim()).filter(Boolean).map(s => {
            const [b, c] = s.split(',').map(x => Number(x.trim()));
            if (!b || !c) throw new Error('Formato inválido: "' + s + '". Usa idLibro,copias.');
            return { bookId: b, stock: c };
        });
        await api('/loans/multipleLoan', { method: 'POST', body: { idUser: num(f.idUser), bookIds } });
        toast('Préstamos creados.'); refresh();
    });
    $('#r2').onclick = () => modal('Devolver varios préstamos', [
        { n: 'ids', l: 'IDs de préstamo separados por coma', r: 1, ph: '8, 9' }
    ], {}, async f => {
        const ids = f.ids.split(',').map(s => Number(s.trim())).filter(Boolean);
        if (!ids.length) throw new Error('Indica al menos un ID.');
        await api('/loans/returnMultipleLoans', { method: 'PATCH', body: ids });
        toast('Préstamos devueltos.'); refresh();
    });
    onAction({
        ret: async id => {
            try { await api('/loans/' + id, { method: 'PATCH' }); toast('Préstamo devuelto.'); rows = rows.map(l => l.id == id ? { ...l, returned: true } : l); draw(); }
            catch (e) { toast(errText(e), 1); }
        }
    });
    if (myId()) byUser();
}

/* ---------- Usuarios (ADMIN) ---------- */
async function viewUsers() {
    $('#view').innerHTML = `<div class="bar"><h2>Usuarios</h2><div class="tools"><select id="flt">
    <option value="">Todos</option><option value="/isPenalized">Penalizados</option><option value="/isNotPenalized">Sin penalizar</option></select></div></div><div id="out"></div>`;
    let rows = [];
    const pen = u => u.penalized ?? u.isPenalized;
    const draw = () => $('#out').innerHTML = table([
        ['ID', u => u.id], ['Usuario', u => esc(u.username)],
        ['Roles', u => esc((u.roles || []).map(r => r.replace('ROLE_', '')).join(', '))],
        ['Estado', u => pen(u) ? `<span class="badge bad">Penalizado hasta ${fdate(u.penalityDate)}</span>` : '<span class="badge ok">Activo</span>'],
        ['', u => `<td class="act">${pen(u) ? '' : btn('pen', u.id, 'Penalizar 30 días')}${btn('del', u.id, 'Eliminar', 'danger')}</td>`]
    ], rows, u => pen(u) ? 's-bad' : 's-ok');
    const load = async () => {
        try { rows = await list('/users' + $('#flt').value); } catch (e) { toast(e.message, 1); rows = []; }
        draw();
    };
    $('#flt').onchange = load;
    onAction({
        pen: async id => {
            if (!confirm('¿Penalizar a este usuario por 30 días?')) return;
            try { await api('/users/penalize/' + id, { method: 'PATCH' }); toast('Usuario penalizado.'); load(); }
            catch (e) { toast(errText(e), 1); }
        },
        del: async id => {
            if (!confirm('¿Eliminar este usuario?')) return;
            try { await api('/users/' + id, { method: 'DELETE' }); toast('Usuario eliminado.'); load(); }
            catch (e) { toast(errText(e), 1); }
        }
    });
    load();
}

/* ---------- Router ---------- */
const routes = { login: viewLogin, books: viewBooks, authors: viewAuthors, loans: viewLoans, users: viewUsers };
async function router() {
    const r = (location.hash || '#/books').slice(2);
    if (!S.token && r !== 'login') { location.hash = '#/login'; return; }
    if (S.token && r === 'login') { location.hash = '#/books'; return; }
    if (r === 'users' && !isAdmin()) { location.hash = '#/books'; return; }
    $('#top').hidden = !S.token;
    $('#nav-users').hidden = !isAdmin();
    $('#who').textContent = S.user || '';
    document.querySelectorAll('#nav a').forEach(a => a.classList.toggle('on', a.dataset.r === r));
    $('#view').onclick = null;
    $('#view').innerHTML = '<p class="muted">Cargando…</p>';
    try { await (routes[r] || viewBooks)(); }
    catch (e) { $('#view').innerHTML = `<p class="err">${esc(e.message)}</p>`; }
}
$('#logout').onclick = logout;
addEventListener('hashchange', router);
router();
