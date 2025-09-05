package com.pdfReaderApp.desktop

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.sp
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.rendering.PDFRenderer
import java.io.File
import kotlin.math.min

// Main composable for displaying PDF content
@Composable
fun contentView(pdfFile: File?, errorMessage: String?, currentPage: Int, userScale: Float) {
	BoxWithConstraints(
		modifier = Modifier.fillMaxSize().background(Color(0xFFF0F0F0)),
		contentAlignment = Alignment.Center
	) {
		val containerWidth = constraints.maxWidth.toFloat()
		val containerHeight = constraints.maxHeight.toFloat()

		when {
			errorMessage != null -> showError(errorMessage)
			pdfFile != null -> showPdfPage(pdfFile, currentPage, userScale, containerWidth, containerHeight)
			else -> showPlaceholder()
		}
	}
}

@Composable
private fun showError(message: String) {
	Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		Text(
			text = message,
			fontSize = 16.sp
		)
	}
}

@Composable
private fun showPlaceholder() {
	Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		Text(
			text = "Open a File to view its content",
			fontSize = 16.sp
		)
	}
}

// Renders and displays the PDF page with scaling
@Composable
private fun showPdfPage(
	file: File,
	pageIndex: Int,
	userScale: Float,
	containerWidth: Float,
	containerHeight: Float
) {
	// Scroll states for horizontal and vertical scrolling
	val stateX = rememberScrollState()
	val stateY = rememberScrollState()

	// Render PDF page as ImageBitmap with the current scale
	val pdfImage: ImageBitmap? = remember(file, pageIndex, containerWidth, containerHeight, userScale) {
		renderPdfPage(file, pageIndex, userScale, containerWidth, containerHeight)
	}

	pdfImage?.let { image ->
		val imageWidth = image.width.toFloat()
		val imageHeight = image.height.toFloat()

		val scrollableModifier = if (imageWidth > containerWidth || imageHeight > containerHeight) {
			Modifier.horizontalScroll(stateX).verticalScroll(stateY)
		} else Modifier

		// Box to display the PDF image centered with optional scrolling
		Box(
			modifier = scrollableModifier.fillMaxSize(),
			contentAlignment = Alignment.Center
		) {
			Image(
				bitmap = image,
				contentDescription = "PDF Page"
			)
		}
	}
}

// Helper function to render PDF page to ImageBitmap
fun renderPdfPage(
	file: File,
	pageIndex: Int,
	scale: Float,
	containerWidth: Float,
	containerHeight: Float
): ImageBitmap {
	PDDocument.load(file).use { document ->
		val page = document.getPage(pageIndex)
		val pageSize = page.mediaBox

		// Calculate DPI to fit the page into the container
		val dpiX = containerWidth / pageSize.width * 72f
		val dpiY = containerHeight / pageSize.height * 72f
		val dpi = min(dpiX, dpiY) * scale

		val renderer = PDFRenderer(document)
		val image = renderer.renderImageWithDPI(pageIndex, dpi)
		return image.toComposeImageBitmap()
	}
}
