<template>
  <!-- ---------------------------------------------------------
  Nome do bloco: Pagina de catalogo de livros disponiveis para troca
  --------------------------------------------------------- -->
  <CabecalhoPrincipal />

  <main class="recipiente-centralizado">

    <!-- Vitrine de Destaque da Curadoria -->
    <section class="vitrine-curadoria">
      <div class="vitrine-curadoria__detalhes">
        <span class="vitrine-curadoria__rotulo">Obra em Evidencia &bull; Esta Semana</span>
        <h1 class="vitrine-curadoria__titulo">Cem Anos de Solidao</h1>
        <p class="vitrine-curadoria__sinopse">
          Exemplar capa dura em estado impecavel disponivel para troca em Maceio.
          O leitor busca edicoes de literatura latino-americana ou classicos do seculo XX.
        </p>
        <div style="display: flex; gap: 14px; align-items: center;">
          <RouterLink to="/mensagens" class="botao botao--primario">Propor troca</RouterLink>
          <span style="font-size: 13px; color: var(--cor-texto-suave);">Proprietario: Felipe Lanches</span>
        </div>
      </div>

      <div class="vitrine-curadoria__capa-container">
        <img
          src="https://covers.openlibrary.org/b/id/12627383-L.jpg"
          alt="Capa de Cem Anos de Solidao"
          class="vitrine-curadoria__capa"
        />
      </div>
    </section>

    <!-- Barra de pesquisa com filtragem reativa -->
    <search class="barra-pesquisa-editorial" role="search">
      <input
        type="search"
        v-model="termoDePesquisa"
        class="barra-pesquisa-editorial__campo"
        placeholder="Pesquise por titulo, autor, genero ou cidade..."
        aria-label="Buscar no catalogo"
      />
      <button type="button" class="botao botao--secundario" style="padding: 8px 18px;">
        Filtros avancados
      </button>
    </search>

    <!-- Situacao da conexao com a API -->
    <p v-if="carregando" style="color: var(--cor-texto-suave); padding: 8px 0;">
      Carregando livros da API...
    </p>
    <p v-else-if="erroDaApi" style="color: var(--cor-texto-suave); padding: 8px 0;">
      {{ erroDaApi }} Exibindo apenas o catalogo de exemplo.
      <button type="button" class="botao botao--secundario" style="padding: 4px 12px; margin-left: 8px;" @click="carregarLivrosDaApi">
        Tentar novamente
      </button>
    </p>

    <!-- Grade editorial com livros filtrados dinamicamente -->
    <div class="grade-editorial-livros">
      <article
        v-for="livro in livrosFiltrados"
        :key="livro.identificador"
        class="cartao-livro-editorial"
      >
        <span class="cartao-livro-editorial__numero">N&#186; {{ livro.numero }}</span>

        <img
          :src="livro.urlCapa"
          :alt="'Capa de ' + livro.titulo"
          class="cartao-livro-editorial__capa-img"
          @error="usarCapaPadrao"
        />

        <div class="cartao-livro-editorial__detalhes">
          <h2 class="cartao-livro-editorial__titulo">{{ livro.titulo }}</h2>
          <p class="cartao-livro-editorial__autor">{{ livro.autor }}</p>

          <div class="cartao-livro-editorial__metadados">
            <span :class="'etiqueta ' + livro.classeEtiqueta">{{ livro.etiqueta }}</span>
            <span class="cartao-livro-editorial__localizacao">{{ livro.localizacao }}</span>
          </div>
        </div>

        <div class="cartao-livro-editorial__rodape">
          <RouterLink to="/mensagens" class="botao botao--primario botao--total">
            Tenho interesse
          </RouterLink>
        </div>
      </article>

      <!-- Estado vazio: exibido quando a pesquisa nao retorna resultados -->
      <p v-if="livrosFiltrados.length === 0" style="color: var(--cor-texto-suave); padding: 24px 0;">
        Nenhum exemplar encontrado para a pesquisa informada.
      </p>
    </div>

  </main>
</template>

<script setup>
// ---------------------------------------------------------
// Nome do bloco: Logica da pagina de catalogo de livros
// Carrega os livros da API Folheio, junta com o catalogo de exemplo
// e faz a pesquisa reativa em tempo real
// ---------------------------------------------------------
import { ref, computed, onMounted } from 'vue';
import CabecalhoPrincipal from '../componentes/CabecalhoPrincipal.vue';
import { listarLivros } from '../servicos/api.js';

const CAPA_PADRAO = '/capa_padrao.svg';

// Livros vindos da API (GET /books) e estado da requisicao
const livrosDaApi = ref([]);
const carregando = ref(false);
const erroDaApi = ref('');

// Converte o livro da API para o formato usado pelos cartoes da pagina
function converterLivroDaApi(livro) {
  return {
    identificador: livro.id,
    titulo: livro.titulo,
    autor: livro.autor,
    urlCapa: CAPA_PADRAO,
    etiqueta: livro.genero || 'Disponivel',
    classeEtiqueta: 'etiqueta--troca',
    localizacao: livro.usuarioId ? `Anunciado por ${livro.usuarioId}` : '',
  };
}

async function carregarLivrosDaApi() {
  carregando.value = true;
  erroDaApi.value = '';
  try {
    const livros = await listarLivros();
    livrosDaApi.value = livros
      .filter((livro) => livro.disponivel !== false)
      .reverse() // mais recentes primeiro
      .map(converterLivroDaApi);
  } catch (erro) {
    erroDaApi.value = erro.message;
  } finally {
    carregando.value = false;
  }
}

// Troca capas que nao carregaram pela capa padrao
function usarCapaPadrao(evento) {
  if (!evento.target.src.endsWith(CAPA_PADRAO)) evento.target.src = CAPA_PADRAO;
}

onMounted(carregarLivrosDaApi);

// Termo digitado pelo usuario no campo de pesquisa
const termoDePesquisa = ref('');

// Catalogo de livros disponiveis para troca
const catalogoDeLivros = ref([
  {
    identificador: 1,
    numero: '01',
    titulo: 'Little Fires Everywhere',
    autor: 'Celeste Ng',
    urlCapa: 'https://covers.openlibrary.org/b/id/12667447-L.jpg',
    etiqueta: 'Disponivel',
    classeEtiqueta: 'etiqueta--troca',
    localizacao: 'Maceio - AL',
  },
  {
    identificador: 2,
    numero: '02',
    titulo: 'Duna',
    autor: 'Frank Herbert',
    urlCapa: 'https://covers.openlibrary.org/b/id/15228531-L.jpg',
    etiqueta: 'Ficcao Cientifica',
    classeEtiqueta: 'etiqueta--destaque',
    localizacao: 'Maceio - AL',
  },
  {
    identificador: 3,
    numero: '03',
    titulo: 'O Hobbit',
    autor: 'J.R.R. Tolkien',
    urlCapa: 'https://covers.openlibrary.org/b/id/14849956-L.jpg',
    etiqueta: 'Disponivel',
    classeEtiqueta: 'etiqueta--troca',
    localizacao: 'Maceio - AL',
  },
  {
    identificador: 4,
    numero: '04',
    titulo: 'Ensaio Sobre a Cegueira',
    autor: 'Jose Saramago',
    urlCapa: 'https://covers.openlibrary.org/b/id/14618040-L.jpg',
    etiqueta: 'Literatura',
    classeEtiqueta: 'etiqueta--destaque',
    localizacao: 'Maceio - AL',
  },
]);

// Catalogo completo: livros da API primeiro, depois os de exemplo, numerados em sequencia
const catalogoCompleto = computed(() =>
  [...livrosDaApi.value, ...catalogoDeLivros.value].map((livro, indice) => ({
    ...livro,
    numero: String(indice + 1).padStart(2, '0'),
  })),
);

// Propriedade computada: filtra o catalogo com base no termo de pesquisa
const livrosFiltrados = computed(() => {
  const termoBuscaNormalizado = termoDePesquisa.value.toLowerCase().trim();

  if (!termoBuscaNormalizado) {
    return catalogoCompleto.value;
  }

  return catalogoCompleto.value.filter((livro) => {
    return (
      livro.titulo.toLowerCase().includes(termoBuscaNormalizado) ||
      livro.autor.toLowerCase().includes(termoBuscaNormalizado) ||
      livro.etiqueta.toLowerCase().includes(termoBuscaNormalizado) ||
      livro.localizacao.toLowerCase().includes(termoBuscaNormalizado)
    );
  });
});
</script>
