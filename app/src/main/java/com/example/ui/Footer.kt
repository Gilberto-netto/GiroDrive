package com.example.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Footer() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        Text(
            text = "Todos os direitos Reservados",
            fontSize = 10.sp,
            color = color,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Desenvolvido por: Gilberto Rodrigues",
            fontSize = 10.sp,
            color = color,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Startup NextIa.Class",
            fontSize = 10.sp,
            color = color,
            textAlign = TextAlign.Center
        )
    }
}
