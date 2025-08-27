package com.pdfReaderApp.desktop

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun contentView(pdfImage: ImageBitmap?, errorMessage: String?) {
	Box(
		modifier = Modifier.fillMaxSize().padding(16.dp),
		contentAlignment = Alignment.Center
	) {
		when {
			errorMessage != null -> Text(errorMessage, fontSize = 16.sp)
			pdfImage != null -> Image(bitmap = pdfImage, contentDescription = "PDF Page")
			else -> Text("Open a File to view its content", fontSize = 16.sp)
		}
	}
}