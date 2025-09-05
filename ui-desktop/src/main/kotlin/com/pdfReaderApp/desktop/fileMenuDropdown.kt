import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdfreader.core.service.impl.pdf.PdfBoxService
import java.awt.FileDialog
import java.awt.Frame
import java.awt.image.BufferedImage
import java.io.File

/**
 * Composable for the "File" menu dropdown.
 * Allows opening a PDF file and returns both the File and its first page as ImageBitmap.
 */
@Composable
fun fileMenuDropdown(onOpenFile: (File, ImageBitmap) -> Unit) {
	var fileMenuExpanded by remember { mutableStateOf(false) }
	val pdfService = PdfBoxService() // PDF rendering service

	Box {
		// Interaction source for hover effect on the button
		val interactionSource = remember { MutableInteractionSource() }
		val isHovered by interactionSource.collectIsHoveredAsState()

		// --- File Button ---
		TextButton(
			onClick = { fileMenuExpanded = true },
			interactionSource = interactionSource,
			colors = ButtonDefaults.textButtonColors(
				contentColor = if (isHovered) Color.Black else Color.Gray
			),
			modifier = Modifier.height(32.dp)
		) {
			Text(
				text = "File",
				fontSize = 14.sp,
				fontWeight = FontWeight.Bold
			)
		}

		// --- Dropdown Menu ---
		DropdownMenu(
			expanded = fileMenuExpanded,
			onDismissRequest = { fileMenuExpanded = false },
			offset = DpOffset(0.dp, 0.dp),
			modifier = Modifier.width(100.dp)
		) {
			openFileMenuItem(pdfService) { file, imageBitmap ->
				onOpenFile(file, imageBitmap)
				fileMenuExpanded = false
			}
		}
	}
}

/**
 * Composable for the "Open" menu item.
 * Opens a file dialog and renders the first page of the selected PDF.
 */
@Composable
private fun openFileMenuItem(pdfService: PdfBoxService, onFileSelected: (File, ImageBitmap) -> Unit) {
	DropdownMenuItem(onClick = {
		try {
			val fd = FileDialog(null as Frame?, "Open PDF", FileDialog.LOAD)
			fd.isVisible = true
			val file = fd.file?.let { File(fd.directory, it) }
			if (file != null) {
				val buffered: BufferedImage = pdfService.renderPage(file.absolutePath, 0)
				val imageBitmap = buffered.toComposeImageBitmap()
				onFileSelected(file, imageBitmap)
			}
		} catch (e: Exception) {
			println("Failed to open PDF: ${e.message}")
		}
	}) {
		Text(
			text = "Open",
			fontSize = 12.sp,
			fontWeight = FontWeight.Bold
		)
	}
}
