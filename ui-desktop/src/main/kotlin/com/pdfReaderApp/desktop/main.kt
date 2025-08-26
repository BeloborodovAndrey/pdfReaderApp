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
import com.pdfreader.core.model.PdfDocument
import com.pdfreader.core.service.abstraction.PdfService
import com.pdfreader.core.service.impl.PdfBoxService
import java.io.File

fun main() = application {
	Window(onCloseRequest = { exitApplication() }, title = "PDF Reader App") {
		MaterialTheme {
			val pdfService: PdfService = PdfBoxService()

			var pdfImage by remember { mutableStateOf<ImageBitmap?>(null) }
			var currentFile by remember { mutableStateOf<File?>(null) }
			var currentDocument by remember { mutableStateOf<PdfDocument?>(null) }
			var currentPage by remember { mutableStateOf(0) }
			var totalPages by remember { mutableStateOf(1) }
			var symbolsCount by remember { mutableStateOf(0) }
			var errorMessage by remember { mutableStateOf<String?>(null) }

			Column(modifier = Modifier.fillMaxSize()) {
				// Верхний тулбар
				toolbar(
					onOpenFile = { file, _ ->
						try {
							val document = pdfService.open(file.absolutePath)
							currentFile = file
							currentDocument = document
							currentPage = 0
							totalPages = pdfService.getPageCount(document)
							pdfImage = pdfService.renderPage(file.absolutePath, currentPage).toComposeImageBitmap()
							symbolsCount = pdfService.getSymbolsCount(document, currentPage)
							errorMessage = null
						} catch (e: Exception) {
							errorMessage = "Failed to open PDF: ${e.message}"
						}
					}
				)

				// Контент занимает оставшееся пространство
				Box(
					modifier = Modifier
						.weight(1f)
						.fillMaxWidth(),
					contentAlignment = Alignment.Center
				) {
					contentView(pdfImage, errorMessage)
				}

				// Нижний статус-бар с кнопками листания
				if (currentDocument != null) {
					statusBar(
						currentPage = currentPage + 1,
						totalPages = totalPages,
						symbolsCount = symbolsCount,
						onPreviousPage = {
							currentDocument?.let { doc ->
								if (currentPage > 0 && currentFile != null) {
									currentPage--
									pdfImage = pdfService.renderPage(currentFile!!.absolutePath, currentPage)
										.toComposeImageBitmap()
									symbolsCount = pdfService.getSymbolsCount(doc, currentPage)
								}
							}
						},
						onNextPage = {
							currentDocument?.let { doc ->
								if (currentPage < totalPages - 1 && currentFile != null) {
									currentPage++
									pdfImage = pdfService.renderPage(currentFile!!.absolutePath, currentPage)
										.toComposeImageBitmap()
									symbolsCount = pdfService.getSymbolsCount(doc, currentPage)
								}
							}
						},
						fileType = "PDF"
					)
				}
			}
		}
	}
}