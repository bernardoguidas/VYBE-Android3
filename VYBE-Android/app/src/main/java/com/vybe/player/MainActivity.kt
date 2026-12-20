@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.vybe.player

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()
    private val search: SearchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VybeTheme(vm.look) { Root(vm, search) } }
    }
}

@Composable
fun VybeTheme(look: Look, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLook provides look) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = look.accent,
                onPrimary = look.onAccent,
                secondary = look.accent,
                background = Color(0xFF0E0E0E),
                surface = Color(0xFF181818),
                surfaceVariant = Color(0xFF262626),
                onBackground = Color.White,
                onSurface = Color.White,
                onSurfaceVariant = Color(0xFFB3B3B3),
                error = Color(0xFFFF6B6B),
            ),
            content = content,
        )
    }
}

@Composable
fun Root(vm: MainViewModel, search: SearchViewModel) {
    var tab by remember { mutableIntStateOf(0) }
    var showFull by remember { mutableStateOf(false) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    val context = LocalContext.current
    val storagePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { vm.checkStorage() }
    var askStorage by remember { mutableStateOf(true) }
    // ao voltar das configuracoes do Android, confere se o acesso aos arquivos foi liberado
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) vm.checkStorage() }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    if (!vm.storageOk && askStorage) {
        AlertDialog(
            onDismissRequest = { askStorage = false },
            title = { Text("Salvar em Downloads?") },
            text = {
                Text(
                    "Para guardar tudo em Downloads/VYBE MUSICS (com as pastas MP3 e MP4), o VYBE precisa de acesso aos arquivos. " +
                        "Sem isso, os arquivos ficam na pasta interna do app.",
                )
            },
            confirmButton = {
                TextButton(onClick = { askStorage = false; requestStorageAccess(context, storagePermission) }) { Text("Permitir") }
            },
            dismissButton = { TextButton(onClick = { askStorage = false }) { Text("Agora não") } },
        )
    }
    Box(Modifier.fillMaxSize()) {
        AppBackground(vm)
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Column {
                    if (vm.current != null) MiniPlayer(vm) { showFull = true }
                    NavigationBar(containerColor = panel()) {
                        NavigationBarItem(selected = tab == 0, onClick = { tab = 0 },
                            icon = { Icon(Icons.Filled.PlayArrow, null) }, label = { Text("Player") })
                        NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                            icon = { Icon(VIcons.Movie, null) }, label = { Text("Vídeos") })
                        NavigationBarItem(selected = tab == 2, onClick = { tab = 2 },
                            icon = { Icon(Icons.Filled.Add, null) }, label = { Text("Baixar") })
                        NavigationBarItem(selected = tab == 3, onClick = { tab = 3 },
                            icon = { Icon(Icons.Filled.Settings, null) }, label = { Text("Config") })
                    }
                }
            },
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (tab) {
                    0 -> PlayerScreen(vm)
                    1 -> VideosScreen(vm)
                    2 -> DownloadScreen(search, vm)
                    else -> SettingsScreen(vm, storagePermission)
                }
            }
        }
        if (showFull) FullPlayer(vm) { showFull = false }
    }
}

/** Android 11+: abre a tela "Acesso a todos os arquivos"; Android 10 ou menos: pede a permissao de gravar. */
fun requestStorageAccess(context: Context, legacyLauncher: ActivityResultLauncher<String>) {
    if (Build.VERSION.SDK_INT >= 30) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        } catch (_: Exception) {
            context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    } else {
        legacyLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
    }
}
