package ca.gbc.comp3074.antoine_andre.rentready

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1. Home / Equipment Catalogue
@Composable
fun HomeScreen(
    equipment: List<Equipment>,
    isGrid: Boolean,
    onToggleGrid: () -> Unit,
    onEquipmentClick: (Equipment) -> Unit,
    onProfileClick: () -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    // Keep only items in the chosen category that also match the search text.
    // "All" skips the category check and shows every item.
    val visibleItems = equipment.filter { item ->
        (selectedCategory == "All" || item.category == selectedCategory) &&
            item.name.contains(searchText, ignoreCase = true)
    }

    val categories = listOf(
        "All" to R.string.category_all,
        "Cameras" to R.string.category_cameras,
        "Audio" to R.string.category_audio,
        "Computers" to R.string.category_computers
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(20.dp))

        // titles + profile icon button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.header_equipment_rental),
                    fontSize = 13.sp,
                    color = MutedText,
                    letterSpacing = 1.sp
                )
                Text(
                    stringResource(R.string.app_title),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkText
                )
            }
            IconButton(
                onClick = onProfileClick,
                modifier = Modifier
                    .size(48.dp)
                    .background(AccentGray, CircleShape)
                    .border(1.5.dp, BorderDark, CircleShape)
            ) {
                Icon(
                    Icons.Default.AccountCircle,
                    contentDescription = stringResource(R.string.cd_profile),
                    tint = DarkText
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Search field
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_hint)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(6.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BorderDark,
                unfocusedBorderColor = BorderDark,
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite
            )
        )

        Spacer(Modifier.height(16.dp))

        // Category filter buttons. They scroll sideways on narrow screens.
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { (key, labelRes) ->
                val padding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)

                if (selectedCategory == key) {
                    Button(
                        onClick = { selectedCategory = key },
                        contentPadding = padding,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkText,
                            contentColor = Color.White
                        )
                    ) {
                        Text(stringResource(labelRes), fontSize = 13.sp, maxLines = 1)
                    }
                } else {
                    OutlinedButton(
                        onClick = { selectedCategory = key },
                        contentPadding = padding,
                        border = BorderStroke(1.dp, BorderDark),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CardWhite,
                            contentColor = DarkText
                        )
                    ) {
                        Text(stringResource(labelRes), fontSize = 13.sp, maxLines = 1)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Section title and item count
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.equipment_section),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                modifier = Modifier.weight(1f)
            )
            Text(
                pluralStringResource(R.plurals.items_count, visibleItems.size, visibleItems.size),
                color = MutedText,
                fontSize = 13.sp
            )
            // Switches between the list and the two-column grid.
            TextButton(
                onClick = onToggleGrid,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text(
                    stringResource(if (isGrid) R.string.view_list else R.string.view_grid),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (visibleItems.isEmpty()) {
            Text(
                stringResource(R.string.no_equipment),
                color = MutedText,
                fontSize = 15.sp
            )
        } else if (isGrid) {
            // Two-column grid with a compact card.
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                gridItems(visibleItems, key = { it.id }) { item ->
                    GridEquipmentCard(item, onClick = { onEquipmentClick(item) })
                }
            }
        } else {
            // Full-width list cards.
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(visibleItems, key = { it.id }) { item ->
                    EquipmentCard(item, onClick = { onEquipmentClick(item) })
                }
            }
        }
    }
}

@Composable
fun EquipmentCard(item: Equipment, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.5.dp, BorderDark)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImagePlaceholder(item.emoji, 72)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkText)
                // Show the item's category under its name.
                Text(
                    item.category,
                    fontSize = 13.sp,
                    color = MutedText
                )
            }
            StatusPill(item.status, reserved = item.status == "Reserved")
        }
    }
}

// Compact card used by the two-column grid.
@Composable
fun GridEquipmentCard(item: Equipment, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.5.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ImagePlaceholder(item.emoji, 64)
            Spacer(Modifier.height(8.dp))
            Text(
                item.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
            Text(item.category, fontSize = 12.sp, color = MutedText)
            Spacer(Modifier.height(6.dp))
            StatusPill(item.status, reserved = item.status == "Reserved")
        }
    }
}