package com.pdfReaderApp.desktop

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.pdfreader.core.model.DocumentModel
import com.pdfreader.core.service.abstraction.DocumentService
import com.pdfreader.core.service.impl.DefaultDocumentServiceFactory
import com.pdfreader.core.service.impl.pdf.PdfBoxService
import com.pdfreader.core.service.impl.txt.TxtBoxService
import java.io.File

fun main() = application {
	Window(onCloseRequest = { exitApplication() }, title = "Document Reader App") {
		MaterialTheme {
			val factory = DefaultDocumentServiceFactory(
				PdfBoxService() as DocumentService<DocumentModel>,
				TxtBoxService() as DocumentService<DocumentModel>
			)

			var documentService by remember { mutableStateOf<DocumentService<DocumentModel>?>(null) }
			var currentDocument by remember { mutableStateOf<DocumentModel?>(null) }
			var currentFile by remember { mutableStateOf<File?>(null) }
			var currentPage by remember { mutableStateOf(0) }
			var totalPages by remember { mutableStateOf(1) }
			var symbolsCount by remember { mutableStateOf(0) }
			var errorMessage by remember { mutableStateOf<String?>(null) }
			var pdfImage by remember { mutableStateOf<ImageBitmap?>(null) }

			Column(modifier = Modifier.fillMaxSize()) {
				// Верхний тулбар
				toolbar(
					onOpenFile = { file, _ ->
						try {
							val service = factory.getService(file)
							documentService = service

							val document = service.open(file.absolutePath)
							currentDocument = document
							currentFile = file

							currentPage = 0
							totalPages = service.getPageCount(document)
							pdfImage = service.renderPage(file.absolutePath, currentPage).toComposeImageBitmap()
							symbolsCount = service.getSymbolsCount(document, currentPage)
							errorMessage = null
						} catch (e: Exception) {
							errorMessage = "Failed to open file: ${e.message}"
						}
					}
				)

				// Контент
				Box(
					modifier = Modifier.weight(1f).fillMaxWidth(),
					contentAlignment = Alignment.Center
				) {
					contentView(pdfImage, errorMessage)
				}

				// Нижний статус-бар с кнопками листания
				if (currentDocument != null && documentService != null) {
					val service = documentService!!
					statusBar(
						currentPage = currentPage + 1,
						totalPages = totalPages,
						symbolsCount = symbolsCount,
						onPreviousPage = {
							if (currentPage > 0 && currentFile != null) {
								currentPage--
								pdfImage = service.renderPage(currentFile!!.absolutePath, currentPage).toComposeImageBitmap()
								symbolsCount = service.getSymbolsCount(currentDocument!!, currentPage)
							}
						},
						onNextPage = {
							if (currentPage < totalPages - 1 && currentFile != null) {
								currentPage++
								pdfImage = service.renderPage(currentFile!!.absolutePath, currentPage).toComposeImageBitmap()
								symbolsCount = service.getSymbolsCount(currentDocument!!, currentPage)
							}
						},
						fileType = service.format
					)
				}
			}
		}
	}
}