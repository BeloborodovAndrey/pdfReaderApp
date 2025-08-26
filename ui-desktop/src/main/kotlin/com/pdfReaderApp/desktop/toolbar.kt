package com.pdfReaderApp.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import java.io.File

@Composable
fun toolbar(onOpenFile: (File, ImageBitmap) -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.height(40.dp)
			.background(Color(0xFFEFFFCF)), // бледно-лаймовый
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.Start
	) {
		fileMenuDropdown(onOpenFile)
		Spacer(Modifier.width(16.dp))
	}
}