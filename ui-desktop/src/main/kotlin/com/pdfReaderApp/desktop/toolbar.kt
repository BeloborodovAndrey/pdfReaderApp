package com.pdfReaderApp.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import fileMenuDropdown
import java.io.File

/**
 * Composable for the top toolbar.
 * Currently contains the "File" menu dropdown.
 * Can be extended later with more buttons or actions.
 *
 * @param onOpenFile Lambda callback when a file is selected via the File menu.
 */
@Composable
fun toolbar(onOpenFile: (File, ImageBitmap) -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.height(40.dp)
			.background(Color(0xFFEFFFCF)), // Light lime background
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.Start
	) {
		// --- File menu dropdown ---
		fileMenuDropdown(onOpenFile)

		Spacer(modifier = Modifier.width(16.dp))

		// Future toolbar buttons can be added here
	}
}
