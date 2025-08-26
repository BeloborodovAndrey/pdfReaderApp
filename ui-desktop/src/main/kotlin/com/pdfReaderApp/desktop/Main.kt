package com.pdfReaderApp.desktop

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.pdfreader.core.service.impl.PdfBoxService
import java.awt.FileDialog
import java.awt.Frame
import java.awt.image.BufferedImage
import java.io.File

fun main() = application {
	Window(onCloseRequest = ::exitApplication, title = "PDF Reader App") {
		MaterialTheme {
			val pdfService = PdfBoxService()
			var pdfImage: ImageBitmap? by remember { mutableStateOf(null) }
			var errorMessage: String? by remember { mutableStateOf<String?>(null) }
			var fileMenuExpanded by remember { mutableStateOf(false) }

			Column(modifier = Modifier.fillMaxSize()) {
				// Custom toolbar
				Row(
					modifier = Modifier
						.fillMaxWidth()
						.height(32.dp)
						.background(Color(0xFFEEEEEE)),
					verticalAlignment = Alignment.CenterVertically
				) {
					Box {
						val interactionSource = remember { MutableInteractionSource() }
						val isHovered by interactionSource.collectIsHoveredAsState()

						TextButton(
							onClick = { fileMenuExpanded = true },
							interactionSource = interactionSource,
							colors = ButtonDefaults.textButtonColors(
								contentColor = if (isHovered) Color.Black else Color.Gray
							),
							modifier = Modifier.height(32.dp).padding(horizontal = 8.dp)
						) {
							Text(
								"File",
								fontFamily = FontFamily.Serif,
								fontSize = 14.sp
							)
						}

						DropdownMenu(
							expanded = fileMenuExpanded,
							onDismissRequest = { fileMenuExpanded = false },
							offset = DpOffset(x = 0.dp, y = 0.dp), // ближе к кнопке
							modifier = Modifier.width(100.dp) // уменьшенная ширина меню
						) {
							DropdownMenuItem(onClick = {
								fileMenuExpanded = false
								val fd = FileDialog(null as Frame?, "Open PDF", FileDialog.LOAD)
								fd.isVisible = true
								val file = fd.file?.let { File(fd.directory, it) }
								if (file != null) {
									try {
										errorMessage = null
										val buffered: BufferedImage =
											pdfService.renderPage(file.absolutePath, 0)
										pdfImage = buffered.toComposeImageBitmap()
									} catch (e: Exception) {
										errorMessage = "Failed to open PDF: ${e.message}"
									}
								}
							}) {
								Text(
									"Open",
									fontSize = 12.sp,
									fontWeight = FontWeight.Bold // жирный текст
								)
							}
						}
					}
				}

				// Content
				Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
					when {
						errorMessage != null -> Text(errorMessage!!)
						pdfImage != null -> Image(bitmap = pdfImage!!, contentDescription = "PDF Page")
						else -> Text("Open a PDF to view its content")
					}
				}
			}
		}
	}
}