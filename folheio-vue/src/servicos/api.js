// ---------------------------------------------------------
// Nome do bloco: Cliente HTTP da API Folheio (Spring Boot)
// Centraliza as chamadas as rotas /books usadas pelo site.
// O endereco vem de VITE_API_URL (arquivo .env); padrao: localhost:8080
// ---------------------------------------------------------

const ENDERECO_API = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/$/, '');

async function requisitar(caminho, opcoes = {}) {
  const controlador = new AbortController();
  const limite = setTimeout(() => controlador.abort(), 15000);

  try {
    const resposta = await fetch(`${ENDERECO_API}${caminho}`, {
      headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
      signal: controlador.signal,
      ...opcoes,
    });
    const dados = await resposta.json().catch(() => null);

    if (!resposta.ok) {
      // A API devolve os erros no formato { "erro": "mensagem" }
      throw new Error(dados?.erro || `Erro ${resposta.status} ao falar com a API.`);
    }
    return dados;
  } catch (erro) {
    if (erro.name === 'AbortError') throw new Error('A API demorou para responder. Tente novamente.');
    if (erro instanceof TypeError) throw new Error('Nao foi possivel conectar a API. Confira se ela esta rodando.');
    throw erro;
  } finally {
    clearTimeout(limite);
  }
}

export function listarLivros(busca) {
  const consulta = busca ? `?q=${encodeURIComponent(busca)}` : '';
  return requisitar(`/books${consulta}`);
}

export function buscarLivro(id) {
  return requisitar(`/books/${encodeURIComponent(id)}`);
}

export function publicarLivro(livro) {
  return requisitar('/books', { method: 'POST', body: JSON.stringify(livro) });
}
