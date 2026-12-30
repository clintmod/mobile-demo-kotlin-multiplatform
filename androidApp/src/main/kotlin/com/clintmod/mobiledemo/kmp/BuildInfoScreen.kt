package com.clintmod.mobiledemo.kmp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class) // TopAppBar
@Composable
fun BuildInfoScreen(info: BuildInfo) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
        Scaffold(topBar = { TopAppBar(title = { Text("KMP Pipeline Demo") }) }) { padding ->
            Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {
                if (info.isLocal) {
                    Text("Local build", Modifier.padding(horizontal = 16.dp))
                } else {
                    Row("Version", info.version)
                    Row("Build number", info.number.toString())
                    Row("Built at", info.builtAt)
                    Row("Commit", info.shortCommit)
                }
            }
        }
    }
}

@Composable
private fun Row(label: String, value: String) {
    ListItem(supportingContent = { Text(value) }) { Text(label) }
}
