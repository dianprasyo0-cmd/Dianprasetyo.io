package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.Product
import com.example.ui.theme.ShopeeOrange
import com.example.ui.theme.ShopeeOrangeLight
import com.example.ui.viewmodel.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: Int,
    viewModel: ProductViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEditProduct: (Int) -> Unit
) {
    val context = LocalContext.current
    var product by remember { mutableStateOf<Product?>(null) }

    val isGeneratingCopy by viewModel.isGeneratingCopy.collectAsStateWithLifecycle()
    val generatedCopy by viewModel.generatedCopy.collectAsStateWithLifecycle()
    val copyError by viewModel.copyError.collectAsStateWithLifecycle()

    // Fetch product details
    LaunchedEffect(productId) {
        viewModel.getProductById(productId) {
            product = it
        }
        viewModel.clearPromoCopy()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Produk Promo") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    product?.let {
                        IconButton(
                            onClick = { onNavigateToEditProduct(it.id) },
                            modifier = Modifier.testTag("detail_edit_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Produk")
                        }
                    }
                }
            )
        },
        bottomBar = {
            product?.let { p ->
                Surface(
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Share product link
                        OutlinedButton(
                            onClick = {
                                shareText(
                                    context = context,
                                    title = p.title,
                                    text = "Yuk cek produk promo '${p.title}' ini di Shopee! Rp ${String.format("%,.0f", p.price).replace(",", ".")}. Link: ${p.shopeeLink}"
                                )
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ShopeeOrange),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("share_link_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Bagikan")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Bagikan")
                        }

                        // Open in Shopee (Intent link)
                        Button(
                            onClick = {
                                openShopeeLink(context, p.shopeeLink)
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ShopeeOrange, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(50.dp)
                                .testTag("buy_shopee_button")
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Beli")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Beli di Shopee", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (product == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ShopeeOrange)
            }
        } else {
            val p = product!!
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Product Image Banner
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = p.imageUrl,
                        contentDescription = p.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        contentScale = ContentScale.Crop
                    )
                    
                    if (p.promoTag.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .padding(16.dp)
                                .background(ShopeeOrange, shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .align(Alignment.TopStart)
                        ) {
                            Text(
                                text = p.promoTag,
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Category
                    Text(
                        text = p.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ShopeeOrange,
                        modifier = Modifier
                            .background(ShopeeOrangeLight, shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Title
                    Text(
                        text = p.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Price Layout
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                val formattedPrice = String.format("%,.0f", p.price).replace(",", ".")
                                Text(
                                    text = "Rp $formattedPrice",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Black,
                                    color = ShopeeOrange
                                )
                                
                                if (p.originalPrice != null && p.originalPrice > p.price) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val formattedOriginal = String.format("%,.0f", p.originalPrice).replace(",", ".")
                                        Text(
                                            text = "Rp $formattedOriginal",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            textDecoration = TextDecoration.LineThrough
                                        )

                                        val discountPercent = ((p.originalPrice - p.price) / p.originalPrice * 100).toInt()
                                        Text(
                                            text = "-$discountPercent%",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ShopeeOrange,
                                            modifier = Modifier
                                                .background(ShopeeOrangeLight, shape = RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // --- AI COPYWRITER PANEL ---
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_copywriter_panel"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                        ),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = androidx.compose.ui.graphics.SolidColor(ShopeeOrange.copy(alpha = 0.3f))
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI",
                                    tint = ShopeeOrange
                                )
                                Text(
                                    text = "Asisten Salin Promo AI (Gemini)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = "Butuh caption menarik untuk dibagikan ke WA Status, Telegram, atau Instagram? Biarkan Gemini AI merangkai kata promosi yang persuasif untuk produk ini dalam satu klik!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Generate/Output Section
                            AnimatedContent(
                                targetState = Pair(isGeneratingCopy, generatedCopy),
                                label = "CopywritingContent"
                            ) { (loading, text) ->
                                when {
                                    loading -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            CircularProgressIndicator(color = ShopeeOrange, modifier = Modifier.size(24.dp))
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Sedang menulis caption keren...", fontSize = 12.sp, color = ShopeeOrange)
                                        }
                                    }
                                    text != null -> {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(8.dp))
                                                    .padding(12.dp)
                                            ) {
                                                Text(
                                                    text = text,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    lineHeight = 18.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            
                                            Spacer(modifier = Modifier.height(12.dp))
                                            
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                // Copy Button
                                                OutlinedButton(
                                                    onClick = {
                                                        copyToClipboard(context, text)
                                                        Toast.makeText(context, "Berhasil disalin!", Toast.LENGTH_SHORT).show()
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.weight(1f).testTag("copy_promo_button")
                                                ) {
                                                    Icon(Icons.Default.ContentCopy, contentDescription = "Salin")
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Salin Caption", fontSize = 12.sp)
                                                }

                                                // Share Copy Button
                                                Button(
                                                    onClick = {
                                                        shareText(context, p.title, text)
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = ShopeeOrange),
                                                    modifier = Modifier.weight(1.2f).testTag("share_promo_button")
                                                ) {
                                                    Icon(Icons.Default.Share, contentDescription = "Bagikan")
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Bagikan Caption", fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                    else -> {
                                        Button(
                                            onClick = { viewModel.generatePromoCopyForProduct(p) },
                                            modifier = Modifier.fillMaxWidth().testTag("generate_promo_button"),
                                            colors = ButtonDefaults.buttonColors(containerColor = ShopeeOrange),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = "Buat")
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Buat Caption Promo AI")
                                        }
                                    }
                                }
                            }

                            copyError?.let { err ->
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Error: $err",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Description Label
                    Text(
                        text = "Deskripsi Produk",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Description text
                    Text(
                        text = p.description,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(100.dp)) // Extra padding for bottom bar
                }
            }
        }
    }
}

private fun openShopeeLink(context: Context, link: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal membuka link. Pastikan browser atau Shopee terpasang.", Toast.LENGTH_SHORT).show()
    }
}

private fun shareText(context: Context, title: String, text: String) {
    try {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Bagikan lewat:")
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal membagikan link.", Toast.LENGTH_SHORT).show()
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Promo Copywriting", text)
    clipboard.setPrimaryClip(clip)
}
