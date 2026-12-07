// Front-end simples do MVP (sem dependências). Todo texto vindo da API é inserido com textContent,
// nunca com innerHTML, para evitar execução de conteúdo inserido (XSS).
let credenciais = null;
let familiaSelecionada = null;

const $ = (id) => document.getElementById(id);

function mostrar(idTela) {
    document.querySelectorAll('.tela').forEach((t) => t.classList.add('hidden'));
    $(idTela).classList.remove('hidden');
    if (idTela === 'tela-inicio') carregarAlertas();
    if (idTela === 'tela-estoque') carregarEstoque();
    if (idTela === 'tela-entrega') limparBusca();
}

async function api(caminho, opcoes = {}) {
    const resp = await fetch(caminho, {
        ...opcoes,
        headers: {
            'Content-Type': 'application/json',
            Authorization: 'Basic ' + credenciais,
            ...(opcoes.headers || {}),
        },
    });
    const corpo = resp.status === 204 ? null : await resp.json().catch(() => null);
    return { ok: resp.ok, status: resp.status, corpo };
}

function el(tag, texto, classe) {
    const e = document.createElement(tag);
    if (texto !== undefined) e.textContent = texto;
    if (classe) e.className = classe;
    return e;
}

// Login
$('form-login').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    credenciais = btoa($('usuario').value + ':' + $('senha').value);
    const r = await api('/api/itens');
    if (!r.ok) {
        credenciais = null;
        $('erro-login').textContent = 'Usuário ou senha inválidos.';
        $('erro-login').classList.remove('hidden');
        return;
    }
    $('erro-login').classList.add('hidden');
    $('nome-usuario').textContent = $('usuario').value;
    $('btn-sair').classList.remove('hidden');
    mostrar('tela-inicio');
});

$('btn-sair').addEventListener('click', () => {
    credenciais = null;
    $('senha').value = '';
    $('btn-sair').classList.add('hidden');
    mostrar('tela-login');
});

document.querySelectorAll('[data-ir]').forEach((b) =>
    b.addEventListener('click', () => mostrar(b.dataset.ir)));

// Tela 1: alerta de itens em falta (RF04)
async function carregarAlertas() {
    const r = await api('/api/itens');
    const emFalta = (r.corpo || []).filter((i) => i.emFalta);
    const alerta = $('alerta-estoque');
    alerta.replaceChildren();
    if (emFalta.length === 0) {
        alerta.classList.add('hidden');
        return;
    }
    alerta.append(el('strong', '⚠ ' + emFalta.length + ' item(ns) em falta no estoque'), el('br'),
        document.createTextNode(emFalta.map((i) => i.nome).join(', ')));
    alerta.classList.remove('hidden');
}

// Tela 2: busca com status do mês (RF02) e confirmação (RF03)
let temporizador;
function limparBusca() {
    $('busca').value = '';
    $('lista-familias').replaceChildren();
    $('info-busca').textContent = '';
    $('confirmacao').classList.add('hidden');
    // Ajuste da 1ª validação: o cursor já fica no campo de busca para atender a próxima família.
    setTimeout(() => $('busca').focus(), 0);
}

$('busca').addEventListener('input', () => {
    clearTimeout(temporizador);
    const termo = $('busca').value.trim();
    $('confirmacao').classList.add('hidden');
    if (termo.length < 3) {
        $('lista-familias').replaceChildren();
        $('info-busca').textContent = termo ? 'Digite pelo menos 3 letras.' : '';
        return;
    }
    temporizador = setTimeout(() => buscar(termo), 300);
});

async function buscar(termo) {
    const r = await api('/api/familias?busca=' + encodeURIComponent(termo));
    const lista = $('lista-familias');
    lista.replaceChildren();
    const familias = r.corpo || [];
    $('info-busca').textContent = familias.length + ' família(s) encontrada(s)';
    familias.forEach((f) => {
        const li = el('li');
        const b = el('button');
        b.type = 'button';
        const info = el('span');
        info.append(el('strong', f.nomeResponsavel), el('br'), el('span', (f.bairro ? f.bairro + ' · ' : '') + f.telefone, 'small'));
        const tag = f.disponivel
            ? el('span', '✔ Disponível', 'tag g')
            : el('span', '⚠ Retirou ' + new Date(f.ultimaRetiradaNoMes).toLocaleDateString('pt-BR', { day: '2-digit', month: '2-digit' }), 'tag o');
        b.append(info, tag);
        b.addEventListener('click', () => {
            familiaSelecionada = f;
            $('nome-confirmacao').textContent = f.nomeResponsavel;
            $('confirmacao').classList.remove('hidden');
            $('btn-confirmar').focus();
        });
        li.append(b);
        lista.append(li);
    });
}

$('btn-cancelar').addEventListener('click', () => $('confirmacao').classList.add('hidden'));

$('btn-confirmar').addEventListener('click', async () => {
    const r = await api('/api/entregas', { method: 'POST', body: JSON.stringify({ familiaId: familiaSelecionada.id }) });
    const area = $('resultado');
    area.replaceChildren();
    if (r.ok) {
        const ok = el('div', undefined, 'alert ok');
        ok.append(el('strong', '✔ Entrega registrada'), el('br'), document.createTextNode(r.corpo.familia));
        area.append(ok);
        const itens = el('ul', undefined, 'lista');
        r.corpo.itensBaixados.forEach((i) => itens.append(el('li', i.nome + ': ' + i.quantidade + ' ' + i.unidade, 'item-estoque')));
        area.append(el('p', 'Itens baixados do estoque', 'small'), itens);
        r.corpo.alertas.forEach((a) => area.append(
            el('div', '⚠ ' + a.nome + ' abaixo do mínimo: restam ' + a.saldoAtual + ' ' + a.unidade + ' (mínimo ' + a.quantidadeMinima + ').', 'alert warn')));
    } else {
        const erro = el('div', undefined, 'alert block');
        erro.append(el('strong', '⛔ Entrega não registrada'), el('br'),
            document.createTextNode((r.corpo && r.corpo.mensagem) || 'Não foi possível registrar.'));
        if (r.corpo && r.corpo.detalhe) erro.append(el('br'), document.createTextNode(r.corpo.detalhe));
        area.append(erro);
    }
    mostrar('tela-resultado');
});

// Estoque (RF04)
async function carregarEstoque() {
    const r = await api('/api/itens');
    const lista = $('lista-itens');
    lista.replaceChildren();
    (r.corpo || []).forEach((i) => {
        const li = el('li', undefined, 'item-estoque');
        li.append(el('span', i.nome), el('span', i.saldoAtual + ' ' + i.unidade + (i.emFalta ? ' ⚠ Em falta' : ''), i.emFalta ? 'tag o' : 'small'));
        lista.append(li);
    });
}
