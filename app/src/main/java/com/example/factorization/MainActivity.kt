package com.example.factorization

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import com.example.factorization.ui.theme.FactorizationTheme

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

    Column(modifier = modifier) {
        TextField(
            value = inputText,
            onValueChange = { inputText = it },
            label = { Text("x^n + 3x^2の形式で入力") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { resultText = inputText }) {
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
