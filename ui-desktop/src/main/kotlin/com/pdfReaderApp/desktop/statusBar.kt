package com.pdfReaderApp.desktop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun statusBar(
	currentPage: Int,
	totalPages: Int,
	symbolsCount: Int,
	onPreviousPage: () -> Unit,
	onNextPage: () -> Unit,
	fileType: String
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.height(40.dp)
			.background(Color(0xFFEFFFCF))
			.padding(horizontal = 16.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		// Левый блок: Current page
		Text("Current page: $currentPage", fontSize = 12.sp)

		// Центрированный блок: стрелки и X / Y
		Box(
			modifier = Modifier
				.weight(1f),
			contentAlignment = Alignment.Center
		) {
			Row(verticalAlignment = Alignment.CenterVertically) {
				IconButton(onClick = onPreviousPage, modifier = Modifier.size(24.dp)) {
					Canvas(modifier = Modifier.fillMaxSize()) {
						val path = Path().apply {
							moveTo(size.width, 0f)
							lineTo(0f, size.height / 2)
							lineTo(size.width, size.height)
							close()
						}
						drawPath(path, Color.LightGray, style = Fill)
					}
				}

				Text("$currentPage / $totalPages", fontSize = 14.sp, modifier = Modifier.padding(horizontal = 8.dp))

				IconButton(onClick = onNextPage, modifier = Modifier.size(24.dp)) {
					Canvas(modifier = Modifier.fillMaxSize()) {
						val path = Path().apply {
							moveTo(0f, 0f)
							lineTo(size.width, size.height / 2)
							lineTo(0f, size.height)
							close()
						}
						drawPath(path, Color.LightGray, style = Fill)
					}
				}
			}
		}

		// Правый блок: Symbols и Format
		Row(verticalAlignment = Alignment.CenterVertically) {
			Text("Symbols: $symbolsCount", fontSize = 12.sp)
			Spacer(Modifier.width(16.dp))
			Text("Format: $fileType", fontSize = 12.sp)
		}
	}
}