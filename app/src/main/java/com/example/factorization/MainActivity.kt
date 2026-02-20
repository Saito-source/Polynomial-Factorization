package com.example.factorization

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.factorization.factorization.factorizeOverZ
import com.example.factorization.parser.parser
import com.example.factorization.ui.theme.FactorizationTheme
import kotlinx.coroutines.launch // Import launch
import androidx.compose.runtime.rememberCoroutineScope // Import rememberCoroutineScope
import androidx.compose.ui.Alignment

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FactorizationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FactorizationScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun FactorizationScreen(modifier: Modifier = Modifier) {
    var inputText by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("") }
    val polyParser = remember { parser() } // Instantiate parser once
    val coroutineScope = rememberCoroutineScope() // Create a CoroutineScope

    fun onClickButton() {
        coroutineScope.launch { // Launch a coroutine
            try {
                val f = polyParser.internalize(inputText)

                resultText = factorizeOverZ(f).joinToString(separator = "") { g -> "(${polyParser.externalize(g)})" }
            } catch (e: Exception) {
                resultText = "Error: ${e.message}"
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement  = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        TextField(
            value = inputText,
            onValueChange = { inputText = it },
            label = { Text("x^n + 3x^2の形式で入力") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {onClickButton()}){
            Text("因数分解")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = resultText)
    }
}

@Preview(showBackground = true)
@Composable
fun FactorizationScreenPreview() {
    FactorizationTheme {
        FactorizationScreen()
    }
}

