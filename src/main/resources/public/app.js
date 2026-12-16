'use strict';

// ---------- utilidades ----------
const $ = (seletor) => document.querySelector(seletor);
const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

/** Escapa HTML para que dados digitados pelo usuário nunca virem código na página. */
function esc(texto) {
  return String(texto ?? '').replace(/[&<>"']/g, (c) =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

/** "2026-12-11" -> "11/12/2026" (sem usar Date, para evitar problemas de fuso horário). */
function data(iso) {
  if (!iso) return '—';
  const [a, m, d] = iso.split('-');
  return `${d}/${m}/${a}`;
}

let temporizadorToast;
function aviso(mensagem, tipo = 'sucesso') {
  const el = $('#toast');
  el.textContent = mensagem;
  el.className = `toast visivel ${tipo}`;
  clearTimeout(temporizadorToast);
  temporizadorToast = setTimeout(() => (el.className = 'toast'), 4000);
}

/** Chama a API; se o servidor devolver erro, lança uma exceção com a mensagem dele. */
async function api(url, opcoes = {}) {
  const resposta = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...opcoes,
  });
  if (resposta.status === 204) return null;
  const corpo = await resposta.json().catch(() => ({}));
  if (!resposta.ok) throw new Error(corpo.mensagem || 'Erro inesperado.');
  return corpo;
}

/** Executa uma ação e mostra o resultado (sucesso ou a mensagem de erro da API). */
async function executar(acao, mensagemSucesso) {
  try {
    await acao();
    if (mensagemSucesso) aviso(mensagemSucesso);
    await carregarTudo();
  } catch (erro) {
    aviso(erro.message, 'erro');
  }
}

// ---------- abas ----------
document.querySelectorAll('.aba').forEach((botao) => {
  botao.addEventListener('click', () => {
    document.querySelectorAll('.aba').forEach((b) => b.classList.remove('ativa'));
    document.querySelectorAll('.painel').forEach((p) => p.classList.remove('ativo'));
    botao.classList.add('ativa');
    $('#' + botao.dataset.aba).classList.add('ativo');
  });
});

// ---------- renderização ----------
const linhaVazia = (colunas, texto) => `<tr><td class="vazio" colspan="${colunas}">${texto}</td></tr>`;

function renderLivros(livros) {
  $('#tabela-livros').innerHTML = livros.length
    ? livros.map((l) => `
      <tr>
        <td>${esc(l.titulo)}</td>
        <td>${esc(l.autor)}</td>
        <td>${esc(l.isbn)}</td>
        <td><span class="tag ${l.exemplaresDisponiveis > 0 ? 'tag--ok' : 'tag--erro'}">
          ${l.exemplaresDisponiveis} de ${l.exemplaresTotal}</span></td>
        <td class="acoes"><button class="btn btn--pequeno btn--perigo" data-remover-livro="${l.id}">Remover</button></td>
      </tr>`).join('')
    : linhaVazia(5, 'Nenhum livro cadastrado.');
}

function renderUsuarios(usuarios) {
  $('#tabela-usuarios').innerHTML = usuarios.length
    ? usuarios.map((u) => `
      <tr>
        <td>${esc(u.nome)}</td>
        <td>${esc(u.email)}</td>
        <td><span class="tag tag--info">${u.tipo === 'PROFESSOR' ? 'Professor' : 'Aluno'}</span></td>
        <td>${u.prazoEmprestimoDias} dias</td>
        <td>${u.limiteEmprestimos} livros</td>
        <td class="acoes"><button class="btn btn--pequeno btn--perigo" data-remover-usuario="${u.id}">Remover</button></td>
      </tr>`).join('')
    : linhaVazia(6, 'Nenhum usuário cadastrado.');
}

function renderEmprestimos(emprestimos) {
  $('#tabela-emprestimos').innerHTML = emprestimos.length
    ? emprestimos.map((e) => {
        let situacao;
        if (e.dataDevolucao) {
          situacao = `<span class="tag tag--ok">Devolvido em ${data(e.dataDevolucao)}</span>`;
          if (e.diasAtraso > 0) situacao += ` <span class="tag tag--erro">${e.diasAtraso} dia(s) de atraso</span>`;
        } else if (e.diasAtraso > 0) {
          situacao = `<span class="tag tag--erro">Atrasado há ${e.diasAtraso} dia(s)</span>`;
        } else {
          situacao = '<span class="tag tag--info">Em dia</span>';
        }
        const acao = e.dataDevolucao ? '' :
          `<button class="btn btn--pequeno btn--ok" data-devolver="${e.id}">Devolver</button>`;
        return `
          <tr>
            <td>${esc(e.usuarioNome)}</td>
            <td>${esc(e.livroTitulo)}</td>
            <td>${data(e.dataEmprestimo)}</td>
            <td>${data(e.dataPrevista)}</td>
            <td class="quebra">${situacao}</td>
            <td class="acoes">${acao}</td>
          </tr>`;
      }).join('')
    : linhaVazia(6, 'Nenhum empréstimo para mostrar.');
}

function renderMultas(multas) {
  $('#tabela-multas').innerHTML = multas.length
    ? multas.map((m) => `
      <tr>
        <td>${esc(m.usuarioNome)}</td>
        <td>${esc(m.livroTitulo)}</td>
        <td>${m.diasAtraso}</td>
        <td>${moeda.format(m.valor)}</td>
        <td><span class="tag ${m.paga ? 'tag--ok' : 'tag--alerta'}">${m.paga ? 'Paga' : 'Pendente'}</span></td>
        <td class="acoes">${m.paga ? '' :
          `<button class="btn btn--pequeno btn--ok" data-pagar="${m.id}">Marcar como paga</button>`}</td>
      </tr>`).join('')
    : linhaVazia(6, 'Nenhuma multa registrada.');

  const pendentes = multas.filter((m) => !m.paga).length;
  const badge = $('#badge-multas');
  badge.textContent = pendentes;
  badge.hidden = pendentes === 0;
}

function renderSelects(usuarios, livros) {
  const usuarioAtual = $('#select-usuario').value;
  const livroAtual = $('#select-livro').value;
  $('#select-usuario').innerHTML = usuarios.length
    ? usuarios.map((u) => `<option value="${u.id}">${esc(u.nome)}</option>`).join('')
    : '<option value="">Cadastre um usuário primeiro</option>';
  const disponiveis = livros.filter((l) => l.exemplaresDisponiveis > 0);
  $('#select-livro').innerHTML = disponiveis.length
    ? disponiveis.map((l) =>
        `<option value="${l.id}">${esc(l.titulo)} (${l.exemplaresDisponiveis} disp.)</option>`).join('')
    : '<option value="">Nenhum livro disponível</option>';
  // mantém a seleção anterior, se ainda existir
  if ([...$('#select-usuario').options].some((o) => o.value === usuarioAtual)) $('#select-usuario').value = usuarioAtual;
  if ([...$('#select-livro').options].some((o) => o.value === livroAtual)) $('#select-livro').value = livroAtual;
}

// ---------- carga de dados ----------
async function carregarTudo() {
  try {
    const soAtivos = $('#so-ativos').checked;
    const [livros, usuarios, emprestimos, multas] = await Promise.all([
      api('/api/livros'),
      api('/api/usuarios'),
      api(`/api/emprestimos?apenasAtivos=${soAtivos}`),
      api('/api/multas'),
    ]);
    renderLivros(livros);
    renderUsuarios(usuarios);
    renderEmprestimos(emprestimos);
    renderMultas(multas);
    renderSelects(usuarios, livros);
  } catch (erro) {
    aviso('Não foi possível carregar os dados: ' + erro.message, 'erro');
  }
}

// ---------- eventos ----------
$('#form-livro').addEventListener('submit', (ev) => {
  ev.preventDefault();
  const f = ev.target;
  executar(async () => {
    await api('/api/livros', {
      method: 'POST',
      body: JSON.stringify({
        titulo: f.titulo.value, autor: f.autor.value, isbn: f.isbn.value,
        exemplares: Number(f.exemplares.value),
      }),
    });
    f.reset();
  }, 'Livro cadastrado!');
});

$('#form-usuario').addEventListener('submit', (ev) => {
  ev.preventDefault();
  const f = ev.target;
  executar(async () => {
    await api('/api/usuarios', {
      method: 'POST',
      body: JSON.stringify({ nome: f.nome.value, email: f.email.value, tipo: f.tipo.value }),
    });
    f.reset();
  }, 'Usuário cadastrado!');
});

$('#form-emprestimo').addEventListener('submit', (ev) => {
  ev.preventDefault();
  const f = ev.target;
  executar(() => api('/api/emprestimos', {
    method: 'POST',
    body: JSON.stringify({ usuarioId: Number(f.usuarioId.value), livroId: Number(f.livroId.value) }),
  }), 'Empréstimo registrado!');
});

$('#so-ativos').addEventListener('change', carregarTudo);

// Botões criados dinamicamente nas tabelas (delegação de eventos)
document.addEventListener('click', (ev) => {
  const alvo = ev.target.closest('button');
  if (!alvo) return;
  const { removerLivro, removerUsuario, devolver, pagar } = alvo.dataset;

  if (removerLivro && confirm('Remover este livro?')) {
    executar(() => api(`/api/livros/${removerLivro}`, { method: 'DELETE' }), 'Livro removido.');
  } else if (removerUsuario && confirm('Remover este usuário?')) {
    executar(() => api(`/api/usuarios/${removerUsuario}`, { method: 'DELETE' }), 'Usuário removido.');
  } else if (devolver) {
    executar(() => api(`/api/emprestimos/${devolver}/devolucao`, { method: 'POST' }), 'Livro devolvido!');
  } else if (pagar) {
    executar(() => api(`/api/multas/${pagar}/pagamento`, { method: 'POST' }), 'Multa paga!');
  }
});

carregarTudo();
