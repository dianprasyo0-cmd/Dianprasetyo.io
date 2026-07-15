package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Product
import com.example.data.remote.Content
import com.example.data.remote.GeminiService
import com.example.data.remote.Part
import com.example.data.repository.ProductRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatMessage(
    val sender: String, // "user" or "assistant"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class ProductViewModel(
    application: Application,
    private val repository: ProductRepository,
    private val geminiService: GeminiService = GeminiService()
) : AndroidViewModel(application) {

    // Filter states
    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Products flow responding to category and search filters
    val productsState: StateFlow<List<Product>> = combine(
        repository.allProducts,
        _selectedCategory,
        _searchQuery
    ) { allList, category, query ->
        var list = allList
        if (category != "Semua") {
            list = list.filter { it.category.equals(category, ignoreCase = true) }
        }
        if (query.isNotEmpty()) {
            list = list.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
            }
        }
        list
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Copywriting states
    private val _isGeneratingCopy = MutableStateFlow(false)
    val isGeneratingCopy: StateFlow<Boolean> = _isGeneratingCopy.asStateFlow()

    private val _generatedCopy = MutableStateFlow<String?>(null)
    val generatedCopy: StateFlow<String?> = _generatedCopy.asStateFlow()

    private val _copyError = MutableStateFlow<String?>(null)
    val copyError: StateFlow<String?> = _copyError.asStateFlow()

    // Chat states
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("assistant", "Halo! Saya Asisten Belanja Pintar. Ada yang bisa saya bantu? Saya bisa memberikan rekomendasi belanja, membandingkan produk yang terdaftar, atau memberikan tips berbelanja murah di Shopee.")
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAssistantTyping = MutableStateFlow(false)
    val isAssistantTyping: StateFlow<Boolean> = _isAssistantTyping.asStateFlow()

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addProduct(
        title: String,
        price: Double,
        originalPrice: Double?,
        category: String,
        shopeeLink: String,
        imageUrl: String,
        description: String,
        promoTag: String
    ) {
        viewModelScope.launch {
            val img = imageUrl.ifBlank {
                // Return default Unsplash images for categories if blank
                getDefaultImageForCategory(category)
            }
            val product = Product(
                title = title,
                price = price,
                originalPrice = originalPrice,
                category = category,
                shopeeLink = shopeeLink,
                imageUrl = img,
                description = description,
                promoTag = promoTag
            )
            repository.insert(product)
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            repository.insert(product)
        }
    }

    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun getProductById(id: Int, onResult: (Product?) -> Unit) {
        viewModelScope.launch {
            val product = repository.getProductById(id)
            onResult(product)
        }
    }

    fun generatePromoCopyForProduct(product: Product) {
        viewModelScope.launch {
            _isGeneratingCopy.value = true
            _generatedCopy.value = null
            _copyError.value = null
            
            try {
                val formattedPrice = String.format("%,.0f", product.price).replace(",", ".")
                val result = geminiService.generatePromoCopy(
                    title = product.title,
                    price = formattedPrice,
                    promoTag = product.promoTag,
                    description = product.description,
                    shopeeLink = product.shopeeLink
                )
                _generatedCopy.value = result
            } catch (e: Exception) {
                _copyError.value = e.localizedMessage ?: e.message ?: "Terjadi kesalahan tidak dikenal."
            } finally {
                _isGeneratingCopy.value = false
            }
        }
    }

    fun clearPromoCopy() {
        _generatedCopy.value = null
        _copyError.value = null
    }

    fun sendMessageToAssistant(message: String) {
        if (message.isBlank()) return

        val userMsg = ChatMessage("user", message)
        _chatMessages.value = _chatMessages.value + userMsg

        viewModelScope.launch {
            _isAssistantTyping.value = true
            
            // Map our chat messages history to Gemini Content structure
            val historyContent = _chatMessages.value.dropLast(1).map {
                val role = if (it.sender == "user") "user" else "model"
                Content(role = role, parts = listOf(Part(text = it.text)))
            }

            try {
                // Include details about our products in context so AI can recommend them
                val productsContext = productsState.value.joinToString("\n") {
                    "- [ID: ${it.id}] ${it.title} (${it.category}) - Rp ${String.format("%,.0f", it.price).replace(",", ".")} (${it.promoTag}) -> ${it.shopeeLink}"
                }
                
                val augmentedMessage = """
                    $message
                    
                    ---
                    PRODUK TERSEDIA DI TOKO KITA:
                    $productsContext
                    ---
                    (Gunakan daftar produk di atas jika pengguna menanyakan rekomendasi atau barang yang kita miliki. Berikan link Shopee dari produk tersebut agar mereka mudah membelinya!)
                """.trimIndent()

                val reply = geminiService.chatWithAssistant(historyContent, augmentedMessage)
                _chatMessages.value = _chatMessages.value + ChatMessage("assistant", reply)
            } catch (e: Exception) {
                _chatMessages.value = _chatMessages.value + ChatMessage("assistant", "Maaf, koneksi saya sedang terganggu: ${e.localizedMessage}")
            } finally {
                _isAssistantTyping.value = false
            }
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage("assistant", "Halo! Saya Asisten Belanja Pintar. Ada yang bisa saya bantu? Saya bisa memberikan rekomendasi belanja, membandingkan produk yang terdaftar, atau memberikan tips berbelanja murah di Shopee.")
        )
    }

    private fun getDefaultImageForCategory(category: String): String {
        return when (category) {
            "Fashion" -> "https://images.unsplash.com/photo-1483985988355-763728e1935b?auto=format&fit=crop&q=80&w=400"
            "Elektronik" -> "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&q=80&w=400"
            "Rumah Tangga" -> "https://images.unsplash.com/photo-1524758631624-e2822e304c36?auto=format&fit=crop&q=80&w=400"
            "Kecantikan & Kesehatan" -> "https://images.unsplash.com/photo-1596462502278-27bfdc403348?auto=format&fit=crop&q=80&w=400"
            "Makanan & Minuman" -> "https://images.unsplash.com/photo-1504674900247-0877df9cc836?auto=format&fit=crop&q=80&w=400"
            else -> "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&q=80&w=400"
        }
    }
}

class ProductViewModelFactory(
    private val application: Application,
    private val repository: ProductRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
