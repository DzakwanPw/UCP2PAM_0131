package com.example.ucp2pam.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.ui.viewmodel.HewanListViewModel
import com.example.ucp2pam.ui.viewmodel.ListUiState
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onLogout: () -> Unit,
    vm: HewanListViewModel = viewModel()
) {
    // Muat ulang setiap layar ini tampil (pertama kali & setelah kembali dari form)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.load() }

    val snackbarHostState = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<Hewan?>(null) }

    LaunchedEffect(vm.message) {
        vm.message?.let {
            snackbarHostState.showSnackbar(it)
            vm.consumeMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog Hewan") },
                actions = { TextButton(onClick = onLogout) { Text("Keluar") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Tambah hewan")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = vm.query,
                onValueChange = vm::onQueryChange,
                placeholder = { Text("Cari nama atau jenis hewan") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when (val s = vm.uiState) {
                is ListUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                is ListUiState.Error -> Column(
                    Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = vm::load, modifier = Modifier.padding(top = 12.dp)) {
                        Text("Coba lagi")
                    }
                }

                is ListUiState.Success -> {
                    val filtered = s.items.filter {
                        it.nama.contains(vm.query, ignoreCase = true) ||
                                it.jenis.contains(vm.query, ignoreCase = true)
                    }
                    if (filtered.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                if (s.items.isEmpty()) "Belum ada data hewan"
                                else "Tidak ada hasil untuk \"${vm.query}\""
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filtered, key = { it.id }) { hewan ->
                                HewanItem(
                                    hewan = hewan,
                                    onClick = { onEdit(hewan.id) },
                                    onDelete = { toDelete = hewan }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    toDelete?.let { hewan ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus data?") },
            text = { Text("Hapus \"${hewan.nama}\" dari katalog? Tindakan ini tidak bisa dibatalkan.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.delete(hewan.id)
                    toDelete = null
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun HewanItem(hewan: Hewan, onClick: () -> Unit, onDelete: () -> Unit) {
    val harga = "Rp " + NumberFormat.getInstance(Locale("in", "ID")).format(hewan.harga)
    val tersedia = hewan.status == "tersedia"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(hewan.nama, style = MaterialTheme.typography.titleMedium)
                Text(hewan.jenis, style = MaterialTheme.typography.bodyMedium)
                Text(harga, style = MaterialTheme.typography.bodyLarge)
                hewan.tanggalLahir?.takeIf { it.isNotBlank() }?.let {
                    Text("Lahir: ${it.take(10)}", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    if (tersedia) "Tersedia" else "Terjual",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (tersedia) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error
                )
            }
            IconButton(onClick = onClick) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus")
            }
        }
    }
}