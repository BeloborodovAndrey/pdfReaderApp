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

/**
 * Composable for the bottom status bar.
 * Displays current page, total pages, symbol count, file format, and zoom controls.
 */
@Composable
fun statusBar(
	currentPage: Int,
	totalPages: Int,
	symbolsCount: Int,
	onPreviousPage: () -> Unit,
	onNextPage: () -> Unit,
	onZoomIn: () -> Unit,
	onZoomOut: () -> Unit,
	onResetZoom: () -> Unit,
	scale: Float,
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
		// --- Left block: Current page display ---
		Text("Current page: $currentPage", fontSize = 12.sp)

		// --- Center block: Page navigation arrows and page counter ---
		Box(
			modifier = Modifier.weight(1f),
			contentAlignment = Alignment.Center
		) {
			Row(verticalAlignment = Alignment.CenterVertically) {
				pageArrowButton(onClick = onPreviousPage, isLeft = true)
				Text(
					"$currentPage / $totalPages",
					fontSize = 14.sp,
					modifier = Modifier.padding(horizontal = 8.dp)
				)
				pageArrowButton(onClick = onNextPage, isLeft = false)
			}
		}

		// --- Right block: Symbols, Format, and Zoom controls ---
		Row(verticalAlignment = Alignment.CenterVertically) {
			Text("Symbols: $symbolsCount", fontSize = 12.sp)
			Spacer(Modifier.width(16.dp))
			Text("Format: $fileType", fontSize = 12.sp)
			Spacer(Modifier.width(16.dp))

			zoomControls(scale, onZoomIn, onZoomOut, onResetZoom)
		}
	}
}

/**
 * Composable for individual page navigation arrows.
 */
@Composable
private fun pageArrowButton(onClick: () -> Unit, isLeft: Boolean) {
	IconButton(onClick = onClick, modifier = Modifier.size(24.dp)) {
		Canvas(modifier = Modifier.fillMaxSize()) {
			val path = Path().apply {
				if (isLeft) {
					moveTo(size.width, 0f)
					lineTo(0f, size.height / 2)
					lineTo(size.width, size.height)
				} else {
					moveTo(0f, 0f)
					lineTo(size.width, size.height / 2)
					lineTo(0f, size.height)
				}
				close()
			}
			drawPath(path, Color.LightGray, style = Fill)
		}
	}
}

/**
 * Composable for zoom controls block: Zoom out, current scale, Zoom in, Reset.
 */
@Composable
private fun zoomControls(
	scale: Float,
	onZoomIn: () -> Unit,
	onZoomOut: () -> Unit,
	onResetZoom: () -> Unit
) {
	Row(verticalAlignment = Alignment.CenterVertically) {
		IconButton(onClick = onZoomOut, modifier = Modifier.size(24.dp)) {
			Text("–", fontSize = 16.sp, color = Color.DarkGray)
		}
		Text("${(scale * 100).toInt()}%", fontSize = 12.sp, modifier = Modifier.padding(horizontal = 4.dp))
		IconButton(onClick = onZoomIn, modifier = Modifier.size(24.dp)) {
			Text("+", fontSize = 16.sp, color = Color.DarkGray)
		}
		Spacer(Modifier.width(8.dp))
		IconButton(onClick = onResetZoom, modifier = Modifier.size(28.dp)) {
			Text("⟳", fontSize = 14.sp, color = Color.DarkGray) // Reset Zoom
		}
	}
}
