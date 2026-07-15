package com.example.data.repository

import com.example.data.local.ProductDao
import com.example.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart

class ProductRepository(private val productDao: ProductDao) {

    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
        .onStart {
            checkAndPrepopulate()
        }

    fun getProductsByCategory(category: String): Flow<List<Product>> =
        productDao.getProductsByCategory(category)

    fun searchProducts(query: String): Flow<List<Product>> =
        productDao.searchProducts(query)

    suspend fun getProductById(id: Int): Product? =
        productDao.getProductById(id)

    suspend fun insert(product: Product): Long =
        productDao.insertProduct(product)

    suspend fun deleteById(id: Int) =
        productDao.deleteProductById(id)

    private suspend fun checkAndPrepopulate() {
        val currentProducts = productDao.getAllProducts().first()
        if (currentProducts.isEmpty()) {
            val defaultProducts = listOf(
                Product(
                    title = "Sepatu Sneakers Canvas Vintage Retro",
                    price = 119000.0,
                    originalPrice = 199000.0,
                    category = "Fashion",
                    shopeeLink = "https://shopee.co.id/sepatu-sneakers-vintage-retro-aff",
                    imageUrl = "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&q=80&w=400",
                    description = "Sepatu Sneakers Vintage Retro Canvas cocok digunakan untuk aktivitas santai sehari-hari, sekolah, kuliah, maupun hangout. Terbuat dari bahan kanvas berkualitas premium yang kuat, sol karet anti licin, dan insole empuk untuk kenyamanan maksimal sepanjang hari.\n\nSpesifikasi:\n- Bahan: Premium Canvas\n- Sol: Rubber (Karet Anti Slip)\n- Model: Vintage Low Cut\n- Ukuran tersedia: 37 - 44",
                    promoTag = "Diskon 40%"
                ),
                Product(
                    title = "TWS Bluetooth Earphones Bass Booster V5.3",
                    price = 145000.0,
                    originalPrice = 250000.0,
                    category = "Elektronik",
                    shopeeLink = "https://shopee.co.id/tws-bluetooth-earphones-bass-booster",
                    imageUrl = "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&q=80&w=400",
                    description = "Nikmati kualitas suara premium tanpa kabel dengan TWS Earbuds Bass Booster versi Bluetooth 5.3 terbaru. Menghasilkan dentuman bass yang mendalam, treble jernih, serta latensi super rendah yang cocok untuk mendengarkan musik, menonton film, hingga bermain game.\n\nFitur Utama:\n- Bluetooth 5.3 hemat daya dan stabil\n- Smart Touch Control (Play/Pause, Next/Prev, Call)\n- IPX5 Water Resistant (Tahan keringat dan percikan air)\n- Ketahanan baterai hingga 24 jam dengan charging case",
                    promoTag = "Gratis Ongkir"
                ),
                Product(
                    title = "Mug Keramik Minimalis Aesthetic Scandinavian",
                    price = 39000.0,
                    originalPrice = 59000.0,
                    category = "Rumah Tangga",
                    shopeeLink = "https://shopee.co.id/mug-keramik-minimalis-aesthetic-nordic",
                    imageUrl = "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?auto=format&fit=crop&q=80&w=400",
                    description = "Sempurnakan waktu santai Anda saat menikmati teh atau kopi hangat menggunakan Mug Keramik Aesthetic gaya Scandinavian ini. Desainnya yang minimalis dengan sentuhan warna pastel yang lembut akan mempercantik meja kerja, dapur, atau ruang makan Anda.\n\nSpesifikasi:\n- Bahan: Keramik Stoneware Tebal Premium\n- Kapasitas: 350ml\n- Microwave & Dishwasher Safe\n- Dilengkapi gagang ergonomis yang nyaman digenggam",
                    promoTag = "Murah Lebay"
                ),
                Product(
                    title = "Lip Tint Moist Glossy Korean Style",
                    price = 32500.0,
                    originalPrice = 65000.0,
                    category = "Kecantikan & Kesehatan",
                    shopeeLink = "https://shopee.co.id/lip-tint-moist-glossy-korean-style",
                    imageUrl = "https://images.unsplash.com/photo-1586495777744-4413f21062fa?auto=format&fit=crop&q=80&w=400",
                    description = "Dapatkan bibir segar merona alami ala Korea dengan Lip Tint Moist Glossy. Diperkaya dengan kandungan Vitamin E, Jojoba Oil, dan Honey Extract yang mengunci kelembapan bibir seharian tanpa rasa lengket, memberikan warna pigmen tinggi yang tahan lama hingga 12 jam.\n\nKeunggulan:\n- Efek glossy sehat tanpa lengket\n- Pigmentasi tinggi sekali usap\n- Menutrisi bibir pecah-pecah\n- Tersedia pilihan warna natural & fresh",
                    promoTag = "Best Seller"
                ),
                Product(
                    title = "Camilan Basreng Pedas Daun Jeruk Crunchy 500g",
                    price = 24900.0,
                    originalPrice = 35000.0,
                    category = "Makanan & Minuman",
                    shopeeLink = "https://shopee.co.id/camilan-basreng-pedas-daun-jeruk-500g",
                    imageUrl = "https://images.unsplash.com/photo-1599490659223-930b04ade380?auto=format&fit=crop&q=80&w=400",
                    description = "Basreng (Bakso Goreng) super renyah dengan bumbu racikan pedas melimpah dipadukan aroma wangi daun jeruk asli yang segar. Terbuat dari bakso ikan pilihan yang digoreng hingga garing krispi maksimal tanpa menyisakan minyak berlebih. Cocok untuk teman santai atau lauk makan nasi!\n\nDetail:\n- Berat Bersih: 500 gram\n- Kemasan Zipper Lock kedap udara\n- Masa Penyimpanan: 3 bulan\n- 100% Halal dan Tanpa Pengawet Buatan",
                    promoTag = "Terlaris"
                )
            )
            for (product in defaultProducts) {
                productDao.insertProduct(product)
            }
        }
    }
}
