package com.exemplo.aplicativo.data

import android.util.Log
import com.exemplo.aplicativo.R
import com.exemplo.aplicativo.api.Api
import com.exemplo.aplicativo.api.LivroApi
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList

// Um livro do app. coverColors = cores da capa desenhada (quando não tem foto).
data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val genre: String,
    val description: String,
    val wants: String,
    val owner: String,
    val coverColors: List<Long>,
    val coverUri: String? = null,
    val recommended: Boolean = false,
    val mine: Boolean = false, // true = livro publicado por mim
    val coverRes: Int? = null, // imagem da capa (res/drawable-nodpi)
    val art: Int = 0, // ilustração da capa: 1 casa, 2 lua, 3 mar, 4 folhas
    val apiId: String? = null // id do livro na API (null = livro só do app)
)

/** Plano da assinatura literária (Premium) */
data class Plan(val name: String, val price: String, val books: String, val perks: List<String>)

/** Dados do dono do livro, mostrados na tela do livro */
data class OwnerInfo(val name: String, val place: String, val rating: Float?, val reviews: Int, val trades: Int)

data class Message(val text: String, val fromMe: Boolean)

data class Review(val author: String, val stars: Int, val text: String)

/**
 * "Banco de dados" em memória, compartilhado por TODAS as telas.
 * É isso que faz as telas conversarem: publicar um livro aparece no Início,
 * favoritar aparece no Perfil, concluir troca soma no contador, etc.
 * (Quando a API do site estiver pronta, troque isto por chamadas ao ApiService.)
 */
object BookStore {
    var userName by mutableStateOf("")
    var userEmail by mutableStateOf("")
    var userCity by mutableStateOf("")
    var userState by mutableStateOf("")
    var userBirth by mutableStateOf("")
    var userGender by mutableStateOf("")
    var userPhone by mutableStateOf("")
    var userBio by mutableStateOf("")
    var userPhotoUri by mutableStateOf("") // foto escolhida na galeria ("" = sem foto)

    val books = mutableStateListOf(
        Book(17, "Heartstopper: Volume 1", "Alice Oseman", "Romance / HQ", "Quadrinhos em ótimo estado.", "Volume 2", "Nina", listOf(0xFF8FC9B5, 0xFF2E6B55), coverRes = R.drawable.cover_heartstopper1),
        Book(19, "É Assim que Acaba", "Colleen Hoover", "Romance", "Leve desgaste na capa.", "Outro livro da Colleen Hoover", "Sofia", listOf(0xFFE9D3B0, 0xFF8B1A6B), coverRes = R.drawable.cover_assim),
        Book(18, "Heartstopper: Volume 5", "Alice Oseman", "Romance / HQ", "Lido uma vez, impecável.", "Volume 4 ou 6", "Caio", listOf(0xFFA8DCE0, 0xFFE8603C), recommended = true, coverRes = R.drawable.cover_heartstopper5),
        Book(10, "A Culpa é das Estrelas", "John Green", "Romance", "Capa levemente desgastada.", "Romance jovem", "Bruna", listOf(0xFF9BC8EA, 0xFFE6F2FB), recommended = true, coverRes = R.drawable.cover_culpa, art = 10),
        Book(11, "Jogos Vorazes", "Suzanne Collins", "Distopia", "Primeiro livro da trilogia.", "Os outros da trilogia", "Gabriel", listOf(0xFF0D0D0D, 0xFFE0A526), recommended = true, coverRes = R.drawable.cover_jogos, art = 11),
        Book(20, "Vermelho, Branco e Sangue Azul", "Casey McQuiston", "Romance", "Edição de colecionador.", "Romance LGBTQ+", "Léo", listOf(0xFFA9D2EC, 0xFF1F6FA8), recommended = true, coverRes = R.drawable.cover_vermelho),
        Book(21, "Little Fires Everywhere", "Celeste Ng", "Drama", "Em inglês, páginas limpas.", "Drama contemporâneo", "Marcela", listOf(0xFF2F6B4A, 0xFF1C3A4D), recommended = true, coverRes = R.drawable.cover_fires),
        Book(1, "A Casa de Papel", "Carlos Drummond de Andrade", "Poesia", "Edição de capa dura, sem marcações.", "Romance ou poesia", "Marina", listOf(0xFFE9DFD3, 0xFFB8604A), coverRes = R.drawable.cover_casa, art = 1),
        Book(2, "Noites Claras", "Fiódor Dostoiévski", "Clássico", "Algumas páginas amareladas, nada rasgado.", "Ficção científica", "Lucas", listOf(0xFF2F3A44, 0xFF11161B), coverRes = R.drawable.cover_noites, art = 2),
        Book(3, "Mar Aberto", "Virgínia Woolf", "Clássico", "Nunca foi lido, ainda com plástico.", "Qualquer clássico", "Bia", listOf(0xFF9FB3B8, 0xFF3E5560), recommended = true, coverRes = R.drawable.cover_mar, art = 3),
        Book(4, "Cartas ao Sul", "Gabriel García Márquez", "Romance", "Leve marca de dobra na capa.", "Fantasia", "Pedro", listOf(0xFFF1E6DA, 0xFFA8553E), recommended = true, coverRes = R.drawable.cover_cartas, art = 4),
        Book(5, "Crepúsculo", "Stephenie Meyer", "Romance / Fantasia", "Primeiro livro da saga, capa preservada.", "Outro livro de fantasia", "Júlia", listOf(0xFF0B0B0D, 0xFFB3202A), coverRes = R.drawable.cover_crepusculo, art = 5),
        Book(6, "Harry Potter e a Pedra Filosofal", "J.K. Rowling", "Fantasia", "Edição de bolso, páginas limpas.", "Outro da saga", "Rafael", listOf(0xFF14224A, 0xFF3C2A5A), coverRes = R.drawable.cover_harry, art = 6),
        Book(7, "O Senhor dos Anéis", "J.R.R. Tolkien", "Fantasia", "A Sociedade do Anel, lombada firme.", "Fantasia épica", "Davi", listOf(0xFF1B1410, 0xFFD4A537), coverRes = R.drawable.cover_senhor, art = 7),
        Book(8, "1984", "George Orwell", "Distopia", "Algumas anotações a lápis.", "Distopia ou ficção", "Camila", listOf(0xFFE8E2D6, 0xFFB3201F), coverRes = R.drawable.cover_1984, art = 8),
        Book(9, "O Pequeno Príncipe", "Antoine de Saint-Exupéry", "Clássico", "Com ilustrações coloridas.", "Livro infantojuvenil", "Ana", listOf(0xFF9CC4D6, 0xFFE8D79A), recommended = true, coverRes = R.drawable.cover_principe, art = 9),
        Book(12, "Orgulho e Preconceito", "Jane Austen", "Clássico", "Edição comemorativa.", "Romance de época", "Letícia", listOf(0xFFF3E4E1, 0xFFD98A9B), recommended = true, coverRes = R.drawable.cover_orgulho, art = 12),
        Book(13, "Dom Casmurro", "Machado de Assis", "Clássico", "Lombada gasta, miolo ótimo.", "Literatura brasileira", "Henrique", listOf(0xFFD9C6A5, 0xFF5B4630), coverRes = R.drawable.cover_casmurro, art = 13),
        Book(14, "O Hobbit", "J.R.R. Tolkien", "Fantasia", "Capa dura com mapa.", "Aventura", "Thiago", listOf(0xFFCFE3EF, 0xFF5E8C4A), recommended = true, coverRes = R.drawable.cover_hobbit, art = 14),
        Book(15, "It: A Coisa", "Stephen King", "Terror", "Volume grosso, páginas amareladas.", "Suspense ou terror", "Vinícius", listOf(0xFF14110F, 0xFFC0272D), recommended = true, coverRes = R.drawable.cover_it, art = 15),
        Book(16, "O Código Da Vinci", "Dan Brown", "Suspense", "Quase sem uso.", "Thriller", "Paula", listOf(0xFF1A1A22, 0xFFD4A537), recommended = true, coverRes = R.drawable.cover_codigo, art = 16)
    )

    // ---- Premium ----
    val plans = listOf(
        Plan("Descoberta", "R$ 59,90 / mês", "1 livro por mês", listOf("Seminovos selecionados", "Novas vozes independentes")),
        Plan("Exploração", "R$ 99,90 / mês", "2 livros por mês", listOf("Novos e seminovos", "Curadoria por interesses")),
        Plan("Coleção", "R$ 169,90 / mês", "3 livros por mês", listOf("Novos e edições especiais", "Curadoria de autores premium"))
    )
    var currentPlan by mutableStateOf<Plan?>(null) // null = sem assinatura

    val favorites = mutableStateListOf<Int>()

    // ids dos livros que têm conversa aberta (ordem = mais recente primeiro)
    val conversations = mutableStateListOf<Int>()
    private val messages = HashMap<Int, SnapshotStateList<Message>>()

    // trocas concluídas nesta sessão (somam no contador do perfil)
    val completedTrades = mutableStateListOf<Int>()
    val tradesDone: Int get() = completedTrades.size

    // avaliações começam vazias: conta nova não tem histórico
    val reviews = emptyList<Review>()

    // ---- Visualizados ----
    val viewed = mutableStateListOf<Int>() // mais recente primeiro
    fun markViewed(id: Int) { viewed.remove(id); viewed.add(0, id) }

    private val cities = listOf("Niterói · RJ", "São Paulo · SP", "Belo Horizonte · MG", "Curitiba · PR", "Salvador · BA", "Recife · PE", "Porto Alegre · RS")

    /** Perfil do dono. Para donos de exemplo, os números são gerados a partir do nome. */
    fun ownerInfo(book: Book): OwnerInfo {
        if (book.mine) {
            val place = listOf(userCity, userState).filter { it.isNotBlank() }.joinToString(" · ")
            return OwnerInfo(userName, place, null, 0, tradesDone)
        }
        val h = kotlin.math.abs(book.owner.hashCode())
        val reviews = 6 + h % 40
        return OwnerInfo(book.owner, cities[h % cities.size], 4.2f + (h % 8) / 10f, reviews, reviews / 2 + 1)
    }

    fun book(id: Int): Book? = books.firstOrNull { it.id == id }

    fun myBooks(): List<Book> = books.filter { it.mine }

    fun isMine(book: Book) = book.mine

    fun toggleFavorite(id: Int) {
        if (id in favorites) favorites.remove(id) else favorites.add(id)
    }

    // Chame ANTES de navegar para o chat (em um onClick)
    fun openChat(bookId: Int) {
        conversations.remove(bookId)
        conversations.add(0, bookId)
        if (!messages.containsKey(bookId)) messages[bookId] = mutableStateListOf()
    }

    fun messagesFor(bookId: Int): SnapshotStateList<Message> =
        messages.getOrPut(bookId) { mutableStateListOf() }

    fun publish(
        title: String, author: String, genre: String,
        description: String, wants: String, coverUri: String?
    ) {
        val palettes = listOf(
            listOf(0xFFE9DFD3, 0xFFB8604A), listOf(0xFF2F3A44, 0xFF11161B),
            listOf(0xFF9FB3B8, 0xFF3E5560), listOf(0xFFD9CBB8, 0xFF6B5A48)
        )
        val id = proximoId()
        books.add(
            0,
            Book(id, title, author, genre.ifBlank { "Outros" }, description,
                wants.ifBlank { "Aberto a propostas" }, userName, palettes[id % palettes.size], coverUri, mine = true)
        )
        enviarParaApi(id)
    }

    // ---- Integração com a API Folheio (rotas /books) ----

    /** null = ainda não testou, true = API respondeu, false = sem conexão */
    var apiConectada by mutableStateOf<Boolean?>(null)
        private set

    private val escopo = MainScope()
    private val idsDaApi = HashMap<String, Int>() // id da API -> id usado nas telas

    private val paletasApi = listOf(
        listOf(0xFFE9DFD3, 0xFFB8604A), listOf(0xFF2F3A44, 0xFF11161B),
        listOf(0xFF9FB3B8, 0xFF3E5560), listOf(0xFFD9CBB8, 0xFF6B5A48)
    )

    private fun proximoId(): Int =
        maxOf(books.maxOfOrNull { it.id } ?: 0, idsDaApi.values.maxOrNull() ?: 0) + 1

    /** Identificação do usuário enviada como usuarioId para a API. */
    private fun meuUsuarioId(): String = userEmail.ifBlank { userName }.ifBlank { "anonimo" }

    private fun LivroApi.paraBook(): Book {
        val apiId = id.orEmpty()
        val idTela = idsDaApi.getOrPut(apiId) { proximoId() }
        val dono = usuarioId.orEmpty()
        val meu = dono.isNotBlank() && dono == meuUsuarioId()
        return Book(
            id = idTela,
            title = titulo,
            author = autor,
            genre = genero?.ifBlank { null } ?: "Outros",
            description = descricao.orEmpty(),
            wants = "Aberto a propostas",
            owner = if (meu) userName else dono.ifBlank { "Leitor Folheio" },
            coverColors = paletasApi[idTela % paletasApi.size],
            mine = meu,
            apiId = apiId
        )
    }

    /** Busca os livros da API e coloca no topo da lista (os de exemplo continuam). */
    fun sincronizarComApi() {
        escopo.launch {
            try {
                val livros = Api.service.listarLivros()
                    .filter { !it.id.isNullOrBlank() && it.disponivel }
                    .map { it.paraBook() }
                // capas escolhidas no app não vão para a API: mantém as que já estavam aqui
                val capas = books.filter { it.apiId != null && it.coverUri != null }
                    .associate { it.apiId to it.coverUri }
                books.removeAll { it.apiId != null }
                books.addAll(0, livros.reversed().map { it.copy(coverUri = capas[it.apiId]) })
                apiConectada = true
            } catch (e: Exception) {
                Log.w("Folheio", "Não foi possível carregar livros da API", e)
                apiConectada = false
            }
        }
    }

    /** Envia para a API um livro publicado no app. */
    private fun enviarParaApi(idTela: Int) {
        val livro = book(idTela) ?: return
        escopo.launch {
            try {
                val salvo = Api.service.publicarLivro(
                    LivroApi(
                        titulo = livro.title,
                        autor = livro.author,
                        genero = livro.genre,
                        descricao = listOf(livro.description, "Deseja em troca: ${livro.wants}")
                            .filter { it.isNotBlank() }.joinToString("\n"),
                        usuarioId = meuUsuarioId()
                    )
                )
                val apiId = salvo.id ?: return@launch
                idsDaApi[apiId] = idTela
                val i = books.indexOfFirst { it.id == idTela }
                if (i >= 0) books[i] = books[i].copy(apiId = apiId)
                apiConectada = true
            } catch (e: Exception) {
                Log.w("Folheio", "Livro publicado só no app: API indisponível", e)
                apiConectada = false
            }
        }
    }

    /** Conta nova: começa do zero, sem nada de usuário anterior */
    fun register(name: String, birth: String, gender: String, state: String, city: String,
                 phone: String, email: String, photo: String, bio: String) {
        books.removeAll { it.mine }
        favorites.clear(); viewed.clear(); currentPlan = null; conversations.clear(); messages.clear(); completedTrades.clear()
        saveProfile(name, birth, gender, state, city, phone, email, photo, bio)
    }

    /** Guarda tudo que foi preenchido no Criar conta / Editar perfil */
    fun saveProfile(name: String, birth: String, gender: String, state: String, city: String,
                    phone: String, email: String, photo: String, bio: String) {
        renameUser(name.trim())
        userBirth = birth; userGender = gender; userState = state; userCity = city.trim()
        userPhone = phone; userEmail = email.trim(); userPhotoUri = photo; userBio = bio.trim()
    }

    fun renameUser(newName: String) {
        val old = userName
        // os livros que eu publiquei continuam sendo meus
        for (i in books.indices) {
            if (books[i].mine) books[i] = books[i].copy(owner = newName)
        }
        userName = newName
    }
}
