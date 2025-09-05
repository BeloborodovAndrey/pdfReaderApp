package com.pdfReaderApp.desktop

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.pdfreader.core.model.DocumentModel
import com.pdfreader.core.service.abstraction.DocumentService
import com.pdfreader.core.service.impl.DefaultDocumentServiceFactory
import com.pdfreader.core.service.impl.pdf.PdfBoxService
import com.pdfreader.core.service.impl.txt.TxtBoxService
import java.io.File

@Composable
@Preview
fun DocumentReaderApp() {
	// --- Factory for getting service for each file type ---
	val factory = DefaultDocumentServiceFactory(
		PdfBoxService() as DocumentService<DocumentModel>,
		TxtBoxService() as DocumentService<DocumentModel>
	)

	// --- State variables ---
	var documentService by remember { mutableStateOf<DocumentService<DocumentModel>?>(null) }
	var currentDocument by remember { mutableStateOf<DocumentModel?>(null) }
	var currentFile by remember { mutableStateOf<File?>(null) }
	var currentPage by remember { mutableStateOf(0) }
	var totalPages by remember { mutableStateOf(1) }
	var symbolsCount by remember { mutableStateOf(0) }
	var errorMessage by remember { mutableStateOf<String?>(null) }
	var userScale by remember { mutableStateOf(1f) }

	Column(modifier = Modifier.fillMaxSize()) {

		// --- Top toolbar for opening files ---
		toolbar { file, _ ->
			openFile(file, factory,
				{ service, document ->
					documentService = service
					currentDocument = document
					currentFile = file
					currentPage = 0
					totalPages = service.getPageCount(document)
					symbolsCount = service.getSymbolsCount(document, currentPage)
					userScale = 1f
					errorMessage = null
				},
				{ message -> errorMessage = message }
			)
		}

		// --- Main content view ---
		Box(
			modifier = Modifier.weight(1f).fillMaxWidth(),
			contentAlignment = Alignment.Center
		) {
			contentView(currentFile, errorMessage, currentPage, userScale)
		}

		// --- Bottom status bar with paging and zoom ---
		if (currentDocument != null && documentService != null && currentFile != null) {
			val service = documentService!!
			statusBar(
				currentPage + 1,
				totalPages,
				symbolsCount,
				{
					if (currentPage > 0 && currentDocument != null) {
						currentPage--
						symbolsCount = service.getSymbolsCount(currentDocument!!, currentPage)
						userScale = 1f
					}
				},
				{
					if (currentPage < totalPages - 1 && currentDocument != null) {
						currentPage++
						symbolsCount = service.getSymbolsCount(currentDocument!!, currentPage)
						userScale = 1f
					}
				},
				{ userScale = zoomIn(userScale) },
				{ userScale = zoomOut(userScale) },
				{ userScale = 1f },
				userScale,
				service.format
			)
		}
	}
}

// --- Helper functions for file opening and zooming ---
fun openFile(
	file: File,
	factory: DefaultDocumentServiceFactory,
	onDocumentLoaded: (DocumentService<DocumentModel>, DocumentModel) -> Unit,
	onError: (String) -> Unit
) {
	try {
		val service = factory.getService(file)
		val document = service.open(file.absolutePath)
		onDocumentLoaded(service, document)
	} catch (e: Exception) {
		onError("Failed to open file: ${e.message}")
	}
}

fun zoomIn(currentScale: Float): Float = ((currentScale * 10 + 1).toInt() / 10f).coerceAtMost(3f)
fun zoomOut(currentScale: Float): Float = ((currentScale * 10 - 1).toInt() / 10f).coerceAtLeast(0.1f)

// --- Main entry point ---
fun main() = application {
	Window(onCloseRequest = { exitApplication() }, title = "Document Reader App") {
		MaterialTheme {
			DocumentReaderApp()
		}
	}
}
