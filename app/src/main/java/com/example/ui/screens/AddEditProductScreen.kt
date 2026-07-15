package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.ui.theme.ShopeeOrange
import com.example.ui.viewmodel.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    productId: Int?, // Null means "Add Mode", non-null means "Edit Mode"
    viewModel: ProductViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isEditMode = productId != null

    var title by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var originalPriceStr by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Fashion") }
    var shopeeLink by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var promoTag by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var expandedCategoryDropdown by remember { mutableStateOf(false) }
    var existingProduct by remember { mutableStateOf<Product?>(null) }

    val categories = listOf(
        "Fashion", "Elektronik", "Rumah Tangga", 
        "Kecantikan & Kesehatan", "Makanan & Minuman", "Lainnya"
    )

    // Load existing product if Edit Mode
    LaunchedEffect(productId) {
        if (isEditMode) {
            viewModel.getProductById(productId!!) { prod ->
                prod?.let {
                    existingProduct = it
                    title = it.title
                    priceStr = it.price.toInt().toString()
                    originalPriceStr = it.originalPrice?.toInt()?.toString() ?: ""
                    category = it.category
                    shopeeLink = it.shopeeLink
                    imageUrl = it.imageUrl
                    promoTag = it.promoTag
                    description = it.description
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Ubah Produk Promo" else "Tambah Produk Baru") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("form_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header Form
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isEditMode) Icons.Default.EditNote else Icons.Default.AddBusiness,
                            contentDescription = "Icon",
                            tint = ShopeeOrange,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Informasi Produk Shopee",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

                    // 1. Nama Produk
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Nama Produk *") },
                        placeholder = { Text("Contoh: Sepatu Sneakers Canvas Retro") },
                        leadingIcon = { Icon(Icons.Default.Label, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_title"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ShopeeOrange, focusedLabelColor = ShopeeOrange)
                    )

                    // 2. Kategori (Exposed Dropdown Menu)
                    ExposedDropdownMenuBox(
                        expanded = expandedCategoryDropdown,
                        onExpandedChange = { expandedCategoryDropdown = !expandedCategoryDropdown }
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kategori Produk *") },
                            leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategoryDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                                .testTag("input_category"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ShopeeOrange, focusedLabelColor = ShopeeOrange)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedCategoryDropdown,
                            onDismissRequest = { expandedCategoryDropdown = false }
                        ) {
                            categories.forEach { selection ->
                                DropdownMenuItem(
                                    text = { Text(selection) },
                                    onClick = {
                                        category = selection
                                        expandedCategoryDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // 3. Harga Promo & Harga Asli Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = priceStr,
                            onValueChange = { priceStr = it },
                            label = { Text("Harga Promo (Rp) *") },
                            placeholder = { Text("Misal: 119000") },
                            leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_price"),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ShopeeOrange, focusedLabelColor = ShopeeOrange)
                        )

                        OutlinedTextField(
                            value = originalPriceStr,
                            onValueChange = { originalPriceStr = it },
                            label = { Text("Harga Asli (Opsional)") },
                            placeholder = { Text("Misal: 199000") },
                            leadingIcon = { Icon(Icons.Default.MoneyOff, contentDescription = null) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_original_price"),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ShopeeOrange, focusedLabelColor = ShopeeOrange)
                        )
                    }

                    // 4. Link Shopee
                    OutlinedTextField(
                        value = shopeeLink,
                        onValueChange = { shopeeLink = it },
                        label = { Text("Link Shopee / Affiliate *") },
                        placeholder = { Text("https://shopee.co.id/product-name") },
                        leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_link"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ShopeeOrange, focusedLabelColor = ShopeeOrange)
                    )

                    // 5. Link Gambar
                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = { Text("Link Gambar Produk (Opsional)") },
                        placeholder = { Text("Meninggalkan kosong akan memberi gambar default") },
                        leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_image_url"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ShopeeOrange, focusedLabelColor = ShopeeOrange)
                    )

                    // 6. Tag Promosi (Promo Tag)
                    OutlinedTextField(
                        value = promoTag,
                        onValueChange = { promoTag = it },
                        label = { Text("Tag Promosi (Opsional)") },
                        placeholder = { Text("Contoh: Diskon 40% / Gratis Ongkir") },
                        leadingIcon = { Icon(Icons.Default.LocalOffer, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_promo_tag"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ShopeeOrange, focusedLabelColor = ShopeeOrange)
                    )

                    // 7. Deskripsi Produk
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Deskripsi Produk *") },
                        placeholder = { Text("Tuliskan keunggulan produk dan spesifikasi secara mendalam...") },
                        leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp)
                            .testTag("input_description"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ShopeeOrange, focusedLabelColor = ShopeeOrange)
                    )
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cancel Button
                OutlinedButton(
                    onClick = onNavigateBack,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ShopeeOrange),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("cancel_product_button")
                ) {
                    Text("Batal")
                }

                // Save Button
                Button(
                    onClick = {
                        // Validations
                        if (title.isBlank() || priceStr.isBlank() || shopeeLink.isBlank() || description.isBlank()) {
                            Toast.makeText(context, "Mohon lengkapi semua bidang bertanda *", Toast.LENGTH_LONG).show()
                            return@Button
                        }

                        val price = priceStr.toDoubleOrNull()
                        if (price == null) {
                            Toast.makeText(context, "Harga promo harus berupa angka", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val originalPrice = originalPriceStr.toDoubleOrNull()

                        if (isEditMode && existingProduct != null) {
                            // Update
                            val updated = existingProduct!!.copy(
                                title = title,
                                price = price,
                                originalPrice = originalPrice,
                                category = category,
                                shopeeLink = shopeeLink,
                                imageUrl = imageUrl,
                                promoTag = promoTag,
                                description = description
                            )
                            viewModel.updateProduct(updated)
                            Toast.makeText(context, "Produk berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                        } else {
                            // Insert
                            viewModel.addProduct(
                                title = title,
                                price = price,
                                originalPrice = originalPrice,
                                category = category,
                                shopeeLink = shopeeLink,
                                imageUrl = imageUrl,
                                description = description,
                                promoTag = promoTag
                            )
                            Toast.makeText(context, "Produk berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                        }

                        onNavigateBack()
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ShopeeOrange, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(50.dp)
                        .testTag("save_product_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Simpan")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simpan Produk", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
