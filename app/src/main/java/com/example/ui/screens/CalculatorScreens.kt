package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.AppTheme
import com.example.Calculations
import com.example.ThemePalette
import java.text.NumberFormat
import java.util.Locale

// --- Models for multi-row forms ---

data class PriceRow(
    val id: String = java.util.UUID.randomUUID().toString(),
    val panjang: String = "",
    val lebar: String = "",
    val substance: String = "M100/M100/M100",
    val flute: String = "B",
    val diskon: String = "0",
    val qty: String = "1000"
)

data class MoqRow(
    val id: String = java.util.UUID.randomUUID().toString(),
    val panjang: String = "",
    val lebar: String = ""
)

data class TonnageRow(
    val id: String = java.util.UUID.randomUUID().toString(),
    val panjang: String = "",
    val lebar: String = "",
    val substance: String = "M100/M100/M100",
    val flute: String = "B",
    val quantity: String = "1000"
)

data class GodModeState(
    val panjang: String = "",
    val lebar: String = "",
    val substance: String = "K125/M125/K125",
    val flute: String = "B",
    val diskon: String = "0",
    val quantity: String = "1000"
)

// Currency Formatter Utility
fun formatRupiah(value: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(value)
}

// Reusable Searchable Substance Dialog
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubstanceSearchDialog(
    currentSubstance: String,
    palette: ThemePalette,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredSubstances = remember(searchQuery) {
        Calculations.ALL_SUBSTANCES.filter {
            it.contains(searchQuery, ignoreCase = true)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            colors = CardDefaults.cardColors(
                containerColor = if (palette.isGlass) palette.cardBackground else palette.surface
            ),
            border = BorderStroke(
                1.dp,
                if (palette.isGlass) palette.surfaceBorder else palette.surfaceBorder.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pilih Substance",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = palette.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari e.g. K125...", color = palette.textSecondary.copy(alpha = 0.6f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                        focusedContainerColor = palette.inputBackground,
                        unfocusedContainerColor = palette.inputBackground,
                        focusedBorderColor = palette.primary,
                        unfocusedBorderColor = palette.surfaceBorder
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = palette.textSecondary
                        )
                    },
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (filteredSubstances.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tidak ada substance ditemukan",
                                    color = palette.textSecondary,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        itemsIndexed(filteredSubstances) { _, sub ->
                            val isSelected = sub.uppercase() == currentSubstance.uppercase()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) palette.primary.copy(alpha = 0.15f)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        onSelect(sub)
                                        onDismiss()
                                    }
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) palette.primary else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = sub,
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) palette.primary else palette.textPrimary
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Terpilih",
                                        tint = palette.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Reusable Custom Styled Form Input Field with Material 3 styling
@Composable
fun MetricInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    palette: ThemePalette,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Number,
    suffixText: String? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    helperText: String? = null,
    helperColor: Color? = null
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isError) MaterialTheme.colorScheme.error else palette.textSecondary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            } else if (helperText != null) {
                Text(
                    text = helperText,
                    fontSize = 10.sp,
                    color = helperColor ?: palette.accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, fontSize = 13.sp, color = palette.textSecondary.copy(alpha = 0.6f)) },
            singleLine = true,
            isError = isError,
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp, color = palette.textPrimary, fontFamily = FontFamily.Monospace),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary,
                focusedContainerColor = palette.inputBackground,
                unfocusedContainerColor = palette.inputBackground,
                focusedBorderColor = if (isError) MaterialTheme.colorScheme.error else palette.primary,
                unfocusedBorderColor = if (isError) MaterialTheme.colorScheme.error else palette.surfaceBorder.copy(alpha = 0.5f),
                errorBorderColor = MaterialTheme.colorScheme.error,
                errorContainerColor = palette.inputBackground,
                errorLabelColor = MaterialTheme.colorScheme.error
            ),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            suffix = suffixText?.let { { Text(it, fontSize = 11.sp, color = palette.textSecondary) } },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun CopyrightFooter(palette: ThemePalette) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 32.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Divider(
            color = palette.surfaceBorder.copy(alpha = 0.2f),
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Developed by Kelvin",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textSecondary,
            letterSpacing = 0.8.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SocialChip(
                label = "Instagram",
                url = "https://www.instagram.com/kelvingautama9",
                palette = palette,
                uriHandler = uriHandler
            )
            SocialChip(
                label = "LinkedIn",
                url = "https://www.linkedin.com/in/kelvin-vinns",
                palette = palette,
                uriHandler = uriHandler
            )
            SocialChip(
                label = "GitHub",
                url = "https://github.com/kelvingautama9",
                palette = palette,
                uriHandler = uriHandler
            )
        }
    }
}

@Composable
fun SocialChip(
    label: String,
    url: String,
    palette: ThemePalette,
    uriHandler: UriHandler
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(palette.primary.copy(alpha = 0.1f))
            .border(1.dp, palette.primary.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .clickable { uriHandler.openUri(url) }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = palette.primary
        )
    }
}

// --- TAB 1: Price Calculator Screen ---
@Composable
fun PriceCalculatorScreen(palette: ThemePalette) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var rows by remember { mutableStateOf(listOf(PriceRow())) }

    // Substance dialog trigger states
    var activeSubstanceRowIndex by remember { mutableStateOf<Int?>(null) }

    fun addRow() {
        rows = rows + PriceRow()
    }

    fun removeRow(index: Int) {
        if (rows.size > 1) {
            rows = rows.filterIndexed { i, _ -> i != index }
        } else {
            Toast.makeText(context, "Minimal harus ada satu baris", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyRow(index: Int) {
        val row = rows.getOrNull(index) ?: return
        val panjang = row.panjang.toDoubleOrNull() ?: 0.0
        val lebar = row.lebar.toDoubleOrNull() ?: 0.0
        val diskon = row.diskon.toDoubleOrNull() ?: 0.0
        val qty = row.qty.toDoubleOrNull() ?: 0.0

        val hargaSetelahDiskon = Calculations.calculatePrice(panjang, lebar, row.substance, row.flute, diskon)
        val totalHarga = (hargaSetelahDiskon ?: 0.0) * qty
        val beratSesuaiQty = Calculations.calculateTonnage(panjang, lebar, row.substance, row.flute, qty)
        val grammage = Calculations.calculateGrammage(row.substance, row.flute)
        val beratPerPcsInKg = (grammage * (panjang / 1000.0) * (lebar / 1000.0)) / 1000.0
        val moq = Calculations.calculateMOQ(panjang, lebar)

        if (hargaSetelahDiskon == null) {
            Toast.makeText(context, "Substance & Flute tidak cocok untuk perhitungan!", Toast.LENGTH_SHORT).show()
            return
        }

        val idLocale = java.util.Locale("id", "ID")
        val usLocale = java.util.Locale.US
        val moneyFormatter = java.text.NumberFormat.getInstance(idLocale)

        val text = """
            ${row.panjang}x${row.lebar} mm
            ${row.substance} (${row.flute})
            MOQ = ${moneyFormatter.format(Math.round(moq))} pcs
            Harga = Rp ${moneyFormatter.format(Math.round(hargaSetelahDiskon))}
            Berat/pcs = ${String.format(usLocale, "%.4f", beratPerPcsInKg)} kg/pcs
            ---
            Qty: ${moneyFormatter.format(Math.round(qty))} pcs
            Subtotal: Rp ${moneyFormatter.format(Math.round(totalHarga))}
            Total Berat: ${String.format(usLocale, "%.3f", beratSesuaiQty)} TONS
        """.trimIndent()

        clipboardManager.setText(AnnotatedString(text))
        Toast.makeText(context, "Perhitungan Baris ${index + 1} berhasil disalin!", Toast.LENGTH_SHORT).show()
    }

    fun copyAll() {
        val textBuilder = java.lang.StringBuilder()
        val idLocale = java.util.Locale("id", "ID")
        val usLocale = java.util.Locale.US
        val moneyFormatter = java.text.NumberFormat.getInstance(idLocale)

        var grandTotal = 0.0
        var grandWeight = 0.0

        rows.forEachIndexed { index, row ->
            val panjang = row.panjang.toDoubleOrNull() ?: 0.0
            val lebar = row.lebar.toDoubleOrNull() ?: 0.0
            val diskon = row.diskon.toDoubleOrNull() ?: 0.0
            val qty = row.qty.toDoubleOrNull() ?: 0.0

            val hargaSetelahDiskon = Calculations.calculatePrice(panjang, lebar, row.substance, row.flute, diskon) ?: 0.0
            val totalHarga = hargaSetelahDiskon * qty
            val beratSesuaiQty = Calculations.calculateTonnage(panjang, lebar, row.substance, row.flute, qty)
            val grammage = Calculations.calculateGrammage(row.substance, row.flute)
            val beratPerPcsInKg = (grammage * (panjang / 1000.0) * (lebar / 1000.0)) / 1000.0
            val moq = Calculations.calculateMOQ(panjang, lebar)

            grandTotal += totalHarga
            grandWeight += beratSesuaiQty

            textBuilder.append("${row.panjang}x${row.lebar} mm\n")
            textBuilder.append("${row.substance} (${row.flute})\n")
            textBuilder.append("MOQ = ${moneyFormatter.format(Math.round(moq))} pcs\n")
            textBuilder.append("Harga = Rp ${moneyFormatter.format(Math.round(hargaSetelahDiskon))}\n")
            textBuilder.append("Berat/pcs = ${String.format(usLocale, "%.4f", beratPerPcsInKg)} kg/pcs\n")
            textBuilder.append("---\n")
            textBuilder.append("Qty: ${moneyFormatter.format(Math.round(qty))} pcs\n")
            textBuilder.append("Subtotal: Rp ${moneyFormatter.format(Math.round(totalHarga))}\n")
            textBuilder.append("Total Berat: ${String.format(usLocale, "%.3f", beratSesuaiQty)} TONS\n")
            if (index < rows.size - 1) {
                textBuilder.append("\n")
            }
        }

        textBuilder.append("\n==========\n")
        textBuilder.append("GRAND TOTAL: Rp ${moneyFormatter.format(Math.round(grandTotal))}\n")
        textBuilder.append("TOTAL BERAT: ${String.format(usLocale, "%.4f", grandWeight)} TONS")

        clipboardManager.setText(AnnotatedString(textBuilder.toString()))
        Toast.makeText(context, "Seluruh data penawaran disalin ke clipboard!", Toast.LENGTH_LONG).show()
    }

    // Calculations for totals
    val calculatedRowsData = remember(rows) {
        rows.map { row ->
            val panjang = row.panjang.toDoubleOrNull() ?: 0.0
            val lebar = row.lebar.toDoubleOrNull() ?: 0.0
            val diskon = row.diskon.toDoubleOrNull() ?: 0.0
            val qty = row.qty.toDoubleOrNull() ?: 0.0

            val pricePerPcs = Calculations.calculatePrice(panjang, lebar, row.substance, row.flute, diskon)
            val rowTonnage = Calculations.calculateTonnage(panjang, lebar, row.substance, row.flute, qty)
            val subtotal = (pricePerPcs ?: 0.0) * qty

            Triple(pricePerPcs, rowTonnage, subtotal)
        }
    }

    val grandTotalValue = calculatedRowsData.sumOf { it.third }
    val grandTonnageValue = calculatedRowsData.sumOf { it.second }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 120.dp, start = 16.dp, end = 16.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Multi items card list
        itemsIndexed(rows, key = { _, row -> row.id }) { index, row ->
            val rowData = calculatedRowsData.getOrNull(index)
            val pricePerPcs = rowData?.first
            val weight = rowData?.second ?: 0.0
            val subtotal = rowData?.third ?: 0.0

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                colors = CardDefaults.cardColors(
                    containerColor = if (palette.isGlass) palette.cardBackground else palette.surface
                ),
                border = BorderStroke(
                    1.dp,
                    if (palette.isGlass) palette.surfaceBorder else palette.surfaceBorder.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Item Title / Actions row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(palette.primary.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Item ${index + 1}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }

                        // Row action buttons
                        Row {
                            IconButton(onClick = { copyRow(index) }) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Salin Baris",
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (rows.size > 1) {
                                IconButton(onClick = { removeRow(index) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Hapus Baris",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Size Inputs row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricInputField(
                            value = row.panjang,
                            onValueChange = { newVal ->
                                rows = rows.mapIndexed { i, r ->
                                    if (i == index) r.copy(panjang = newVal) else r
                                }
                            },
                            label = "Panjang",
                            placeholder = "mm",
                            palette = palette,
                            modifier = Modifier.weight(1f)
                        )
                        MetricInputField(
                            value = row.lebar,
                            onValueChange = { newVal ->
                                rows = rows.mapIndexed { i, r ->
                                    if (i == index) r.copy(lebar = newVal) else r
                                }
                            },
                            label = "Lebar",
                            placeholder = "mm",
                            palette = palette,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Substance selector
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Substance",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.inputBackground)
                                .border(1.dp, palette.surfaceBorder.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .clickable { activeSubstanceRowIndex = index }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = row.substance,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Dropdown",
                                tint = palette.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Flute & Discount & Qty Inputs row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Flute Select
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Flute",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            val options = listOf("B", "C", "BC")
                            var expanded by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.inputBackground)
                                        .border(1.dp, palette.surfaceBorder.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                        .clickable { expanded = true }
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = row.flute,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Expand",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.background(palette.surface)
                                ) {
                                    options.forEach { opt ->
                                        DropdownMenuItem(
                                            text = { Text(opt, color = palette.textPrimary) },
                                            onClick = {
                                                expanded = false
                                                val splitCount = row.substance.split("/").size
                                                val updatedSubstance = if (opt == "BC" && splitCount < 5) {
                                                    "M100/M100/M100/M100/M100"
                                                } else if ((opt == "B" || opt == "C") && splitCount > 3) {
                                                    "M100/M100/M100"
                                                } else {
                                                    row.substance
                                                }
                                                rows = rows.mapIndexed { i, r ->
                                                    if (i == index) r.copy(flute = opt, substance = updatedSubstance) else r
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        val diskVal = row.diskon.toDoubleOrNull() ?: 0.0
                        val diskonHelperText = if (diskVal > 0.0) {
                            "Disc: +${row.diskon}% cheaper"
                        } else if (diskVal < 0.0) {
                            "Surcharge: ${row.diskon}% dearer"
                        } else {
                            "Normal Price"
                        }
                        val diskonHelperColor = if (diskVal > 0.0) {
                            palette.accent
                        } else if (diskVal < 0.0) {
                            MaterialTheme.colorScheme.error
                        } else {
                            palette.textSecondary
                        }

                        MetricInputField(
                            value = row.diskon,
                            onValueChange = { newVal ->
                                val filtered = newVal.filterIndexed { idx, char ->
                                    char.isDigit() || char == '.' || (char == '-' && idx == 0)
                                }
                                rows = rows.mapIndexed { i, r ->
                                    if (i == index) r.copy(diskon = filtered) else r
                                }
                            },
                            label = "Diskon (%)",
                            placeholder = "%",
                            palette = palette,
                            keyboardType = KeyboardType.Text,
                            helperText = diskonHelperText,
                            helperColor = diskonHelperColor,
                            modifier = Modifier.weight(1.3f)
                        )

                        val pDouble = row.panjang.toDoubleOrNull() ?: 0.0
                        val lDouble = row.lebar.toDoubleOrNull() ?: 0.0
                        val moqVal = Calculations.calculateMOQ(pDouble, lDouble)
                        val qtyVal = row.qty.toDoubleOrNull() ?: 0.0
                        val isQtyUnderMoq = qtyVal < moqVal && qtyVal > 0.0 && moqVal > 0.0 && moqVal != Double.POSITIVE_INFINITY

                        MetricInputField(
                            value = row.qty,
                            onValueChange = { newVal ->
                                rows = rows.mapIndexed { i, r ->
                                    if (i == index) r.copy(qty = newVal) else r
                                }
                            },
                            label = "Quantity",
                            placeholder = "pcs",
                            palette = palette,
                            isError = isQtyUnderMoq,
                            errorMessage = if (moqVal > 0.0 && moqVal != Double.POSITIVE_INFINITY) "Min MOQ: ${String.format("%,.0f", moqVal)}" else null,
                            modifier = Modifier.weight(1.5f)
                        )
                    }

                    // Individual Row Result
                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = palette.surfaceBorder.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            if (pricePerPcs != null) {
                                Text(
                                    text = "Harga/pcs: ${formatRupiah(pricePerPcs)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Subtotal: ${formatRupiah(subtotal)}",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            } else {
                                Text(
                                    text = "Kombinasi Flute & Substance tidak valid!",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        // Weight Column
                        Column(horizontalAlignment = Alignment.End) {
                            val panjang = row.panjang.toDoubleOrNull() ?: 0.0
                            val lebar = row.lebar.toDoubleOrNull() ?: 0.0
                            val qty = row.qty.toDoubleOrNull() ?: 0.0
                            val grammage = Calculations.calculateGrammage(row.substance, row.flute)
                            val beratPerPcsInKg = (grammage * (panjang / 1000.0) * (lebar / 1000.0)) / 1000.0
                            val totalBeratInKg = beratPerPcsInKg * qty
                            val totalBeratInTons = totalBeratInKg / 1000.0

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Weight/pcs",
                                    tint = palette.accent,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "NET: ${String.format("%.4f", beratPerPcsInKg)} KG/PCS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            val idLocale = java.util.Locale("id", "ID")
                            val intFormatter = java.text.NumberFormat.getInstance(idLocale)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Total Berat: ${intFormatter.format(Math.round(totalBeratInKg))} kg (${String.format("%.4f", totalBeratInTons)} ton)",
                                fontSize = 11.sp,
                                color = palette.textSecondary,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Action Buttons Row (Add Item, Copy All)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { addRow() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.secondary,
                        contentColor = palette.accent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Item", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { copyAll() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Salin Semua")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy All", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Grand Total consolidated analysis card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = palette.primary.copy(alpha = 0.08f)
                ),
                border = BorderStroke(
                    1.5.dp,
                    palette.primary.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "GRAND TOTAL ESTIMASI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textSecondary,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = formatRupiah(grandTotalValue),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = palette.primary,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Akumulasi nilai penjualan bruto",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            val grandTotalWeightKg = grandTonnageValue * 1000.0
                            val idLocale = java.util.Locale("id", "ID")
                            val intFormatter = java.text.NumberFormat.getInstance(idLocale)
                            Text(
                                text = "${intFormatter.format(Math.round(grandTotalWeightKg))} kg",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "(${String.format("%.4f", grandTonnageValue)} ton)",
                                fontSize = 11.sp,
                                color = palette.textSecondary,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Total Berat",
                                fontSize = 10.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }

        item {
            CopyrightFooter(palette)
        }
    }

    // Interactive Substance dialog selection
    activeSubstanceRowIndex?.let { index ->
        val activeRow = rows.getOrNull(index)
        if (activeRow != null) {
            SubstanceSearchDialog(
                currentSubstance = activeRow.substance,
                palette = palette,
                onSelect = { selectedSub ->
                    rows = rows.mapIndexed { i, r ->
                        if (i == index) r.copy(substance = selectedSub) else r
                    }
                },
                onDismiss = { activeSubstanceRowIndex = null }
            )
        }
    }
}

// --- TAB 2: MOQ Calculator Screen ---
@Composable
fun MoqCalculatorScreen(palette: ThemePalette) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var rows by remember { mutableStateOf(listOf(MoqRow())) }

    fun addRow() {
        rows = rows + MoqRow()
    }

    fun removeRow(index: Int) {
        if (rows.size > 1) {
            rows = rows.filterIndexed { i, _ -> i != index }
        } else {
            Toast.makeText(context, "Minimal harus ada satu baris", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyRow(index: Int) {
        val row = rows.getOrNull(index) ?: return
        val panjang = row.panjang.toDoubleOrNull() ?: 0.0
        val lebar = row.lebar.toDoubleOrNull() ?: 0.0
        val moq = Calculations.calculateMOQ(panjang, lebar)

        val text = "MOQ (${row.panjang}x${row.lebar}) = ${String.format("%,.0f", moq)} pcs"
        clipboardManager.setText(AnnotatedString(text))
        Toast.makeText(context, "MOQ disalin!", Toast.LENGTH_SHORT).show()
    }

    fun copyAll() {
        val textBuilder = java.lang.StringBuilder()
        textBuilder.append("*Summary MOQ:*\n\n")

        rows.forEachIndexed { index, row ->
            val panjang = row.panjang.toDoubleOrNull() ?: 0.0
            val lebar = row.lebar.toDoubleOrNull() ?: 0.0
            val moq = Calculations.calculateMOQ(panjang, lebar)
            val out = Calculations.hitungOut(lebar)

            textBuilder.append("Item ${index + 1}: ${row.panjang}x${row.lebar} -> *MOQ: ${String.format("%,.0f", moq)} pcs* (Out: $out)\n")
        }

        clipboardManager.setText(AnnotatedString(textBuilder.toString()))
        Toast.makeText(context, "Seluruh MOQ disalin!", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 120.dp, start = 16.dp, end = 16.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        itemsIndexed(rows, key = { _, row -> row.id }) { index, row ->
            val panjang = row.panjang.toDoubleOrNull() ?: 0.0
            val lebar = row.lebar.toDoubleOrNull() ?: 0.0
            val moqResult = Calculations.calculateMOQ(panjang, lebar)
            val outputOut = Calculations.hitungOut(lebar)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                colors = CardDefaults.cardColors(
                    containerColor = if (palette.isGlass) palette.cardBackground else palette.surface
                ),
                border = BorderStroke(
                    1.dp,
                    if (palette.isGlass) palette.surfaceBorder else palette.surfaceBorder.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Title Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(palette.primary.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "MOQ Item ${index + 1}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }

                        Row {
                            IconButton(onClick = { copyRow(index) }) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Salin",
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (rows.size > 1) {
                                IconButton(onClick = { removeRow(index) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Hapus",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Dynamic inputs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricInputField(
                            value = row.panjang,
                            onValueChange = { newVal ->
                                rows = rows.mapIndexed { i, r ->
                                    if (i == index) r.copy(panjang = newVal) else r
                                }
                            },
                            label = "Panjang (mm)",
                            placeholder = "mm",
                            palette = palette,
                            modifier = Modifier.weight(1f)
                        )
                        MetricInputField(
                            value = row.lebar,
                            onValueChange = { newVal ->
                                rows = rows.mapIndexed { i, r ->
                                    if (i == index) r.copy(lebar = newVal) else r
                                }
                            },
                            label = "Lebar (mm)",
                            placeholder = "mm",
                            palette = palette,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = palette.surfaceBorder.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Outputs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Estimasi MOQ:",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                            Text(
                                text = if (moqResult.isInfinite() || moqResult.isNaN()) "0 pcs" else "${String.format("%,.0f", moqResult)} pcs",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.primary,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Out indicator
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.secondary)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Out: $outputOut",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                    }
                }
            }
        }

        // Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { addRow() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.secondary,
                        contentColor = palette.accent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Item", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { copyAll() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Salin Semua")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy All", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            CopyrightFooter(palette)
        }
    }
}

// --- TAB 3: Tonnage Calculator Screen ---
@Composable
fun TonnageCalculatorScreen(palette: ThemePalette) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var rows by remember { mutableStateOf(listOf(TonnageRow())) }

    // Active substance Dialog trigger
    var activeSubstanceRowIndex by remember { mutableStateOf<Int?>(null) }

    fun addRow() {
        rows = rows + TonnageRow()
    }

    fun removeRow(index: Int) {
        if (rows.size > 1) {
            rows = rows.filterIndexed { i, _ -> i != index }
        } else {
            Toast.makeText(context, "Minimal harus ada satu baris", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyRow(index: Int) {
        val row = rows.getOrNull(index) ?: return
        val panjang = row.panjang.toDoubleOrNull() ?: 0.0
        val lebar = row.lebar.toDoubleOrNull() ?: 0.0
        val qty = row.quantity.toDoubleOrNull() ?: 0.0

        val weightPerPcsInKg = Calculations.calculateTonnage(panjang, lebar, row.substance, row.flute, 1.0) * 1000.0
        val rowMOQ = Calculations.calculateMOQ(panjang, lebar)
        val weightAtMOQ = Calculations.calculateTonnage(panjang, lebar, row.substance, row.flute, rowMOQ)

        val text = "Berat/pcs = ${String.format("%.4f", weightPerPcsInKg)} kg/pcs\nBerat sesuai MOQ (${String.format("%,.0f", rowMOQ)} pcs) = ${String.format("%.3f", weightAtMOQ)} ton"
        clipboardManager.setText(AnnotatedString(text))
        Toast.makeText(context, "Berat Baris ${index + 1} disalin!", Toast.LENGTH_SHORT).show()
    }

    fun copyAll() {
        val textBuilder = java.lang.StringBuilder()
        textBuilder.append("*Total Tonnage:*\n")

        var totalTonnage = 0.0

        rows.forEachIndexed { index, row ->
            val panjang = row.panjang.toDoubleOrNull() ?: 0.0
            val lebar = row.lebar.toDoubleOrNull() ?: 0.0
            val qty = row.quantity.toDoubleOrNull() ?: 0.0
            val rowTonnage = Calculations.calculateTonnage(panjang, lebar, row.substance, row.flute, qty)

            totalTonnage += rowTonnage
            textBuilder.append("Item ${index + 1}: ${row.panjang}x${row.lebar}, ${row.substance} (${row.flute}), Qty: ${row.quantity} -> *${String.format("%.3f", rowTonnage)} ton*\n")
        }

        textBuilder.append("\n*GRAND TOTAL:* ${String.format("%.4f", totalTonnage)} tonnes")

        clipboardManager.setText(AnnotatedString(textBuilder.toString()))
        Toast.makeText(context, "Semua data berat disalin!", Toast.LENGTH_SHORT).show()
    }

    val totalTonnage = remember(rows) {
        rows.sumOf { r ->
            val panjang = r.panjang.toDoubleOrNull() ?: 0.0
            val lebar = r.lebar.toDoubleOrNull() ?: 0.0
            val qty = r.quantity.toDoubleOrNull() ?: 0.0
            Calculations.calculateTonnage(panjang, lebar, r.substance, r.flute, qty)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 120.dp, start = 16.dp, end = 16.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        itemsIndexed(rows, key = { _, row -> row.id }) { index, row ->
            val panjang = row.panjang.toDoubleOrNull() ?: 0.0
            val lebar = row.lebar.toDoubleOrNull() ?: 0.0
            val qty = row.quantity.toDoubleOrNull() ?: 0.0
            val rowTonnage = Calculations.calculateTonnage(panjang, lebar, row.substance, row.flute, qty)
            val weightPerPcsInKg = Calculations.calculateTonnage(panjang, lebar, row.substance, row.flute, 1.0) * 1000.0

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                colors = CardDefaults.cardColors(
                    containerColor = if (palette.isGlass) palette.cardBackground else palette.surface
                ),
                border = BorderStroke(
                    1.dp,
                    if (palette.isGlass) palette.surfaceBorder else palette.surfaceBorder.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(palette.primary.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Tonnage Item ${index + 1}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }

                        Row {
                            IconButton(onClick = { copyRow(index) }) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Salin",
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (rows.size > 1) {
                                IconButton(onClick = { removeRow(index) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Hapus",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Size Inputs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricInputField(
                            value = row.panjang,
                            onValueChange = { newVal ->
                                rows = rows.mapIndexed { i, r ->
                                    if (i == index) r.copy(panjang = newVal) else r
                                }
                            },
                            label = "Panjang (mm)",
                            placeholder = "mm",
                            palette = palette,
                            modifier = Modifier.weight(1f)
                        )
                        MetricInputField(
                            value = row.lebar,
                            onValueChange = { newVal ->
                                rows = rows.mapIndexed { i, r ->
                                    if (i == index) r.copy(lebar = newVal) else r
                                }
                            },
                            label = "Lebar (mm)",
                            placeholder = "mm",
                            palette = palette,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Substance Selection Trigger
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Substance",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.inputBackground)
                                .border(1.dp, palette.surfaceBorder.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .clickable { activeSubstanceRowIndex = index }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = row.substance,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Dropdown",
                                tint = palette.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Flute & Quantity
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Flute selector
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Flute",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            val options = listOf("B", "C", "BC")
                            var expanded by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.inputBackground)
                                        .border(1.dp, palette.surfaceBorder.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                        .clickable { expanded = true }
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = row.flute,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Expand",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.background(palette.surface)
                                ) {
                                    options.forEach { opt ->
                                        DropdownMenuItem(
                                            text = { Text(opt, color = palette.textPrimary) },
                                            onClick = {
                                                expanded = false
                                                val splitCount = row.substance.split("/").size
                                                val updatedSub = if (opt == "BC" && splitCount < 5) {
                                                    "M100/M100/M100/M100/M100"
                                                } else if ((opt == "B" || opt == "C") && splitCount > 3) {
                                                    "M100/M100/M100"
                                                } else {
                                                    row.substance
                                                }
                                                rows = rows.mapIndexed { i, r ->
                                                    if (i == index) r.copy(flute = opt, substance = updatedSub) else r
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        val tPanjang = row.panjang.toDoubleOrNull() ?: 0.0
                        val tLebar = row.lebar.toDoubleOrNull() ?: 0.0
                        val tQty = row.quantity.toDoubleOrNull() ?: 0.0
                        val tMoq = Calculations.calculateMOQ(tPanjang, tLebar)
                        val isTQtyUnderMoq = tQty < tMoq && tQty > 0.0 && tMoq > 0.0 && tMoq != Double.POSITIVE_INFINITY

                        MetricInputField(
                            value = row.quantity,
                            onValueChange = { newVal ->
                                rows = rows.mapIndexed { i, r ->
                                    if (i == index) r.copy(quantity = newVal) else r
                                }
                            },
                            label = "Quantity",
                            placeholder = "pcs",
                            palette = palette,
                            isError = isTQtyUnderMoq,
                            errorMessage = if (tMoq > 0.0 && tMoq != Double.POSITIVE_INFINITY) "Min MOQ: ${String.format("%,.0f", tMoq)}" else null,
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    // Row weight result
                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = palette.surfaceBorder.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Berat Total:",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                            val totalWeightKg = rowTonnage * 1000.0
                            val idLocale = java.util.Locale("id", "ID")
                            val intFormatter = java.text.NumberFormat.getInstance(idLocale)
                            Text(
                                text = "${intFormatter.format(Math.round(totalWeightKg))} kg",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.primary,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "(${String.format("%.4f", rowTonnage)} ton)",
                                fontSize = 12.sp,
                                color = palette.textSecondary,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Unit pcs weight
                        Text(
                            text = "${String.format("%.4f", weightPerPcsInKg)} kg/pcs",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { addRow() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.secondary,
                        contentColor = palette.accent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Item", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { copyAll() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Salin Semua")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy All", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Grand Total Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = palette.primary.copy(alpha = 0.08f)
                ),
                border = BorderStroke(1.5.dp, palette.primary.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "GRAND TOTAL BERAT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val totalWeightKg = totalTonnage * 1000.0
                        val idLocale = java.util.Locale("id", "ID")
                        val intFormatter = java.text.NumberFormat.getInstance(idLocale)
                        Text(
                            text = "${intFormatter.format(Math.round(totalWeightKg))} kg",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = palette.primary,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "(${String.format("%.4f", totalTonnage)} Ton)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.Scale,
                        contentDescription = "Scale",
                        tint = palette.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        item {
            CopyrightFooter(palette)
        }
    }

    // Active substance Dialog trigger
    activeSubstanceRowIndex?.let { index ->
        val activeRow = rows.getOrNull(index)
        if (activeRow != null) {
            SubstanceSearchDialog(
                currentSubstance = activeRow.substance,
                palette = palette,
                onSelect = { selectedSub ->
                    rows = rows.mapIndexed { i, r ->
                        if (i == index) r.copy(substance = selectedSub) else r
                    }
                },
                onDismiss = { activeSubstanceRowIndex = null }
            )
        }
    }
}

// --- TAB 4: God Mode Screen ---
@Composable
fun GodModeScreen(palette: ThemePalette) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var state by remember { mutableStateOf(GodModeState()) }

    // Substance Dialog trigger
    var showSubstanceDialog by remember { mutableStateOf(false) }

    // Result calculations
    var resultsCalculated by remember { mutableStateOf(false) }
    var resultPrice by remember { mutableStateOf(0.0) }
    var resultMoq by remember { mutableStateOf(0.0) }
    var resultTonnage by remember { mutableStateOf(0.0) }
    var resultWeightPerPcs by remember { mutableStateOf(0.0) }

    fun calculateGodMode() {
        val panjang = state.panjang.toDoubleOrNull() ?: 0.0
        val lebar = state.lebar.toDoubleOrNull() ?: 0.0
        val diskon = state.diskon.toDoubleOrNull() ?: 0.0
        val qty = state.quantity.toDoubleOrNull() ?: 0.0

        if (panjang <= 0.0 || lebar <= 0.0) {
            Toast.makeText(context, "Mohon masukkan panjang dan lebar yang valid!", Toast.LENGTH_SHORT).show()
            return
        }

        val calculatedPrice = Calculations.calculatePrice(panjang, lebar, state.substance, state.flute, diskon)
        if (calculatedPrice == null) {
            Toast.makeText(context, "Substance & Flute tidak kompatibel!", Toast.LENGTH_SHORT).show()
            return
        }

        resultPrice = calculatedPrice
        resultMoq = Calculations.calculateMOQ(panjang, lebar)
        resultTonnage = Calculations.calculateTonnage(panjang, lebar, state.substance, state.flute, qty)

        val grammage = Calculations.calculateGrammage(state.substance, state.flute)
        val areaInM2 = (panjang / 1000.0) * (lebar / 1000.0)
        resultWeightPerPcs = grammage * areaInM2 // in grams

        resultsCalculated = true
    }

    fun copyGodModeResults() {
        if (!resultsCalculated) return

        val text = """
            Price: ${formatRupiah(resultPrice)}
            MOQ: ${String.format("%,.0f", resultMoq)} pcs
            Weight: ${String.format("%.3f", resultTonnage)} tons
            Weight/pcs: ${String.format("%.2f", resultWeightPerPcs)} g
        """.trimIndent()

        clipboardManager.setText(AnnotatedString(text))
        Toast.makeText(context, "Seluruh hasil kalkulasi God Mode disalin!", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 120.dp, start = 16.dp, end = 16.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Form Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (palette.isGlass) palette.cardBackground else palette.surface
                ),
                border = BorderStroke(
                    1.dp,
                    if (palette.isGlass) palette.surfaceBorder else palette.surfaceBorder.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Spec Sheet & Simulation Inputs",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Size Inputs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricInputField(
                            value = state.panjang,
                            onValueChange = { state = state.copy(panjang = it) },
                            label = "Panjang (mm)",
                            placeholder = "mm",
                            palette = palette,
                            modifier = Modifier.weight(1f)
                        )
                        MetricInputField(
                            value = state.lebar,
                            onValueChange = { state = state.copy(lebar = it) },
                            label = "Lebar (mm)",
                            placeholder = "mm",
                            palette = palette,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Substance Search Selection Button
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Substance",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.inputBackground)
                                .border(1.dp, palette.surfaceBorder.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .clickable { showSubstanceDialog = true }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = state.substance,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Dropdown",
                                tint = palette.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Flute selector, Discount, Quantity
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Flute selector
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Flute",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            val options = listOf("B", "C", "BC")
                            var expanded by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.inputBackground)
                                        .border(1.dp, palette.surfaceBorder.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                        .clickable { expanded = true }
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = state.flute,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Expand",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.background(palette.surface)
                                ) {
                                    options.forEach { opt ->
                                        DropdownMenuItem(
                                            text = { Text(opt, color = palette.textPrimary) },
                                            onClick = {
                                                expanded = false
                                                val splitCount = state.substance.split("/").size
                                                val updatedSub = if (opt == "BC" && splitCount < 5) {
                                                    "M100/M100/M100/M100/M100"
                                                } else if ((opt == "B" || opt == "C") && splitCount > 3) {
                                                    "M100/M100/M100"
                                                } else {
                                                    state.substance
                                                }
                                                state = state.copy(flute = opt, substance = updatedSub)
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        val diskVal = state.diskon.toDoubleOrNull() ?: 0.0
                        val diskonHelperText = if (diskVal > 0.0) {
                            "Disc: +${state.diskon}% cheaper"
                        } else if (diskVal < 0.0) {
                            "Surcharge: ${state.diskon}% dearer"
                        } else {
                            "Normal Price"
                        }
                        val diskonHelperColor = if (diskVal > 0.0) {
                            palette.accent
                        } else if (diskVal < 0.0) {
                            MaterialTheme.colorScheme.error
                        } else {
                            palette.textSecondary
                        }

                        MetricInputField(
                            value = state.diskon,
                            onValueChange = { newVal ->
                                val filtered = newVal.filterIndexed { idx, char ->
                                    char.isDigit() || char == '.' || (char == '-' && idx == 0)
                                }
                                state = state.copy(diskon = filtered)
                            },
                            label = "Diskon (%)",
                            placeholder = "%",
                            palette = palette,
                            keyboardType = KeyboardType.Text,
                            helperText = diskonHelperText,
                            helperColor = diskonHelperColor,
                            modifier = Modifier.weight(1.3f)
                        )

                        val gPanjang = state.panjang.toDoubleOrNull() ?: 0.0
                        val gLebar = state.lebar.toDoubleOrNull() ?: 0.0
                        val gQty = state.quantity.toDoubleOrNull() ?: 0.0
                        val gMoq = Calculations.calculateMOQ(gPanjang, gLebar)
                        val isGQtyUnderMoq = gQty < gMoq && gQty > 0.0 && gMoq > 0.0 && gMoq != Double.POSITIVE_INFINITY

                        MetricInputField(
                            value = state.quantity,
                            onValueChange = { state = state.copy(quantity = it) },
                            label = "Qty Simulation",
                            placeholder = "pcs",
                            palette = palette,
                            isError = isGQtyUnderMoq,
                            errorMessage = if (gMoq > 0.0 && gMoq != Double.POSITIVE_INFINITY) "Min MOQ: ${String.format("%,.0f", gMoq)}" else null,
                            modifier = Modifier.weight(1.5f)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Main Action Submission Button
                    Button(
                        onClick = { calculateGodMode() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = palette.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Bolt, contentDescription = "Calculate")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "CALCULATE SPEC SHEET",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // Consolidated Results Panel (Visible after Calculate)
        item {
            AnimatedVisibility(
                visible = resultsCalculated,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = palette.primary.copy(alpha = 0.05f)
                    ),
                    border = BorderStroke(1.5.dp, palette.primary.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hasil Kalkulasi God Mode",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            IconButton(onClick = { copyGodModeResults() }) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Copy All Results",
                                    tint = palette.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Price Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Estimated Price / pcs", fontSize = 14.sp, color = palette.textSecondary)
                            Text(
                                text = formatRupiah(resultPrice),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.primary,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Divider(color = palette.surfaceBorder.copy(alpha = 0.15f))

                        // MOQ Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Minimum Order Qty (MOQ)", fontSize = 14.sp, color = palette.textSecondary)
                            Text(
                                text = if (resultMoq.isInfinite() || resultMoq.isNaN()) "0 pcs" else "${String.format("%,.0f", resultMoq)} pcs",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Divider(color = palette.surfaceBorder.copy(alpha = 0.15f))

                        // Weight Tonnage
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Estimated Total Weight", fontSize = 14.sp, color = palette.textSecondary)
                            Column(horizontalAlignment = Alignment.End) {
                                val totalWeightKg = resultTonnage * 1000.0
                                val idLocale = java.util.Locale("id", "ID")
                                val intFormatter = java.text.NumberFormat.getInstance(idLocale)
                                Text(
                                    text = "${intFormatter.format(Math.round(totalWeightKg))} kg",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "(${String.format("%.4f", resultTonnage)} ton)",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                        Divider(color = palette.surfaceBorder.copy(alpha = 0.15f))

                        // Weight / pcs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Grammage Weight / pcs", fontSize = 14.sp, color = palette.textSecondary)
                            Column(horizontalAlignment = Alignment.End) {
                                val weightInKg = resultWeightPerPcs / 1000.0
                                Text(
                                    text = "${String.format("%.4f", weightInKg)} kg/pcs",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "(${String.format("%.2f", resultWeightPerPcs)} g)",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            CopyrightFooter(palette)
        }
    }

    // Substance picker
    if (showSubstanceDialog) {
        SubstanceSearchDialog(
            currentSubstance = state.substance,
            palette = palette,
            onSelect = { selectedSub ->
                state = state.copy(substance = selectedSub)
            },
            onDismiss = { showSubstanceDialog = false }
        )
    }
}
