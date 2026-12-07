package br.com.curriculostar.app.ui.pdf

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.gap.dto.Gap
import br.com.curriculostar.app.data.pdf.PdfFile
import br.com.curriculostar.app.ui.common.asString
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PdfControls(viewModel: GeneratePdfViewModel, onOpenGap: (resumeId: String, gap: Gap) -> Unit) {
	val state by viewModel.state.collectAsStateWithLifecycle()
	val context = LocalContext.current

	when (val current = state) {
		GeneratePdfUiState.Idle -> Unit
		GeneratePdfUiState.Generating -> AlertDialog(
			onDismissRequest = {},
			confirmButton = {},
			text = {
				Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
					CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
					Text(stringResource(R.string.pdf_generating))
				}
			},
		)
		is GeneratePdfUiState.WithGaps -> GapsDialog(
			gaps = current.gaps,
			onOpen = { gap ->
				viewModel.complete()
				onOpenGap(current.resumeId, gap)
			},
			onClose = viewModel::complete,
		)
		is GeneratePdfUiState.Ready -> LaunchedEffect(current) {
			share(context, current.file)
			viewModel.complete()
		}
		is GeneratePdfUiState.Error -> AlertDialog(
			onDismissRequest = viewModel::complete,
			icon = { Icon(Icons.Outlined.ErrorOutline, contentDescription = null) },
			title = { Text(stringResource(R.string.pdf_failed)) },
			text = { Text(current.message.asString()) },
			confirmButton = { TextButton(onClick = viewModel::complete) { Text("OK") } },
		)
	}
}

@Composable
private fun GapsDialog(gaps: List<Gap>, onOpen: (Gap) -> Unit, onClose: () -> Unit) {
	AlertDialog(
		onDismissRequest = onClose,
		icon = { Icon(Icons.Outlined.EditNote, contentDescription = null) },
		title = { Text(stringResource(R.string.pdf_gaps_title)) },
		text = {
			Column(Modifier.verticalScroll(rememberScrollState())) {
				Text(
					stringResource(R.string.pdf_gaps_text),
					style = MaterialTheme.typography.bodyMedium,
				)
				gaps.forEach { gap ->
					HorizontalDivider(Modifier.padding(vertical = 8.dp))
					Row(
						modifier = Modifier.fillMaxWidth().clickable { onOpen(gap) },
						verticalAlignment = Alignment.CenterVertically,
					) {
						Column(Modifier.weight(1f)) {
							Text("${gap.where} → ${gap.field}", style = MaterialTheme.typography.titleSmall)
							Text(
								gap.excerpt,
								style = MaterialTheme.typography.bodySmall,
								color = MaterialTheme.colorScheme.error,
							)
						}
						Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
					}
				}
			}
		},
		confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.action_close)) } },
	)
}

private suspend fun share(context: Context, file: PdfFile) {
	val destination = withContext(Dispatchers.IO) {
		val folder = File(context.cacheDir, "pdfs").apply { mkdirs() }
		folder.listFiles()?.forEach { it.delete() }
		File(folder, File(file.name).name).apply { writeBytes(file.content) }
	}
	val address = FileProvider.getUriForFile(context, "${context.packageName}.files", destination)
	val sending = Intent(Intent.ACTION_SEND).apply {
		type = "application/pdf"
		putExtra(Intent.EXTRA_STREAM, address)
		putExtra(Intent.EXTRA_SUBJECT, file.name.removeSuffix(".pdf"))
		addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
	}
	context.startActivity(Intent.createChooser(sending, "Compartilhar currículo"))
}
