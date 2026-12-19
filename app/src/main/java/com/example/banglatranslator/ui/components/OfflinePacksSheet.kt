package com.example.banglatranslator.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.banglatranslator.data.OfflinePackRepository
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.ui.theme.TealDark
import com.example.banglatranslator.ui.theme.TealPrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflinePacksBottomSheet(
    onUseRegionalPhrase: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val packs by OfflinePackRepository.packs.collectAsState()
    val regionalPacks by OfflinePackRepository.regionalPacks.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var selectedPackTab by remember { mutableStateOf(0) } // 0 = Global Languages, 1 = Regional Bangla

    val filteredPacks = remember(packs, searchQuery) {
        if (searchQuery.isBlank()) packs
        else {
            val q = searchQuery.trim().lowercase()
            packs.filter {
                it.language.displayName.lowercase().contains(q) ||
                    it.language.localizedName.lowercase().contains(q)
            }
        }
    }
    val filteredRegionalPacks = remember(regionalPacks, searchQuery) {
        if (searchQuery.isBlank()) regionalPacks
        else {
            val q = searchQuery.trim().lowercase()
            regionalPacks.filter {
                it.regionTitle.lowercase().contains(q) ||
                    it.summary.lowercase().contains(q) ||
                    it.samplePhrases.any { p ->
                        p.english.lowercase().contains(q) || p.dialectPhrase.lowercase().contains(q)
                    }
            }
        }
    }
    val downloadedCount = remember(packs, regionalPacks) {
        packs.count { it.isDownloaded } + regionalPacks.count { it.isDownloaded }
    }
    val totalCount = packs.size + regionalPacks.size

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("offline_packs_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(TealDark, TealPrimary)))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "OFFLINE LANGUAGE PACKS · $downloadedCount/$totalCount READY",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Translate Without Signal",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Download compact on-device packs for travel, factories, and low-connectivity zones.",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_offline_packs_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close offline packs",
                            tint = Color.White
                        )
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search language pack…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("offline_packs_search")
            )

            // Global vs Regional Bangla Packs Switcher (>=48dp touch targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedPackTab == 0,
                    onClick = { selectedPackTab = 0 },
                    label = { Text("Global (${packs.size})", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TealPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("offline_tab_global")
                )
                FilterChip(
                    selected = selectedPackTab == 1,
                    onClick = { selectedPackTab = 1 },
                    label = { Text("Regional Bangla (${regionalPacks.size})", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TealPrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("offline_tab_regional")
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                if (selectedPackTab == 1) {
                    items(filteredRegionalPacks, key = { it.id }) { regPack ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (regPack.isDownloaded) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (regPack.isDownloaded) TealPrimary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("regional_pack_${regPack.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(text = regPack.flagBadge, fontSize = 22.sp)
                                        Column {
                                            Text(
                                                text = regPack.regionTitle,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${regPack.phraseCount} phrases · ${regPack.sizeLabel} · ${regPack.version}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    when {
                                        regPack.isInstalling -> {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = TealPrimary.copy(alpha = 0.14f),
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                                ) {
                                                    Text(
                                                        text = "${(regPack.installProgress * 100).toInt()}%",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TealDark
                                                    )
                                                }
                                            }
                                        }
                                        regPack.isDownloaded -> {
                                            OutlinedButton(
                                                onClick = { OfflinePackRepository.removeRegionalPack(regPack.id) },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("remove_${regPack.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = "Remove regional pack",
                                                    modifier = Modifier.size(16.dp),
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Remove",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                        else -> {
                                            Button(
                                                onClick = {
                                                    coroutineScope.launch {
                                                        OfflinePackRepository.installRegionalPack(regPack.id)
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("install_${regPack.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Download,
                                                    contentDescription = "Download regional pack",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Download",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = regPack.summary,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (regPack.isInstalling) {
                                    val stageHint = when {
                                        regPack.installProgress <= 0.25f -> "Preparing pack · < 1s left"
                                        regPack.installProgress <= 0.50f -> "Saving phrases · < 1s left"
                                        regPack.installProgress <= 0.75f -> "Indexing for offline use · almost done"
                                        else -> "Finishing up…"
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        LinearProgressIndicator(
                                            progress = { regPack.installProgress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = TealPrimary,
                                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        Text(
                                            text = stageHint,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TealPrimary
                                        )
                                    }
                                }

                                // Sample Regional Dialect Previews
                                regPack.samplePhrases.forEach { sample ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = sample.dialectPhrase,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TealDark
                                                )
                                                Text(
                                                    text = "${sample.english} (${sample.phonetic})",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (onUseRegionalPhrase != null) {
                                                TextButton(
                                                    onClick = {
                                                        onDismiss()
                                                        onUseRegionalPhrase(sample.dialectPhrase)
                                                    },
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Text("Try", fontWeight = FontWeight.Bold, color = TealPrimary)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                items(filteredPacks, key = { it.language.code }) { pack ->
                    val isCoreBundled = pack.language == TargetLanguage.BANGLA ||
                        pack.language == TargetLanguage.ENGLISH_US

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (pack.isDownloaded) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (pack.isDownloaded) TealPrimary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offline_pack_${pack.language.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = pack.language.flagEmoji, fontSize = 22.sp)
                                    Column {
                                        Text(
                                            text = pack.language.displayName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${pack.phraseCount} phrases · ${pack.sizeLabel} · ${pack.version}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                when {
                                    pack.isInstalling -> {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = TealPrimary.copy(alpha = 0.14f),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                            ) {
                                                Text(
                                                    text = "${(pack.installProgress * 100).toInt()}%",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TealDark
                                                )
                                            }
                                        }
                                    }
                                    isCoreBundled -> {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = TealPrimary.copy(alpha = 0.14f),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.OfflinePin,
                                                    contentDescription = "Core bundled",
                                                    tint = TealDark,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Bundled",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TealDark
                                                )
                                            }
                                        }
                                    }
                                    pack.isDownloaded -> {
                                        OutlinedButton(
                                            onClick = { OfflinePackRepository.removePack(pack.language) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("remove_pack_${pack.language.name.lowercase()}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Remove pack",
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Remove",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    else -> {
                                        Button(
                                            onClick = {
                                                coroutineScope.launch {
                                                    OfflinePackRepository.installPack(pack.language)
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("install_pack_${pack.language.name.lowercase()}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Download,
                                                contentDescription = "Download pack",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Download",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            if (pack.isInstalling) {
                                val stageHint = when {
                                    pack.installProgress <= 0.25f -> "Preparing pack · < 1s left"
                                    pack.installProgress <= 0.50f -> "Saving phrases · < 1s left"
                                    pack.installProgress <= 0.75f -> "Indexing for offline use · almost done"
                                    else -> "Finishing up…"
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    LinearProgressIndicator(
                                        progress = { pack.installProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = TealPrimary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    Text(
                                        text = stageHint,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TealPrimary
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .heightIn(min = 48.dp)
                    .testTag("bottom_close_offline_packs_btn")
            ) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    }
}
