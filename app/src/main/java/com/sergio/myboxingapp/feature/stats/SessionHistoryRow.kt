package com.sergio.myboxingapp.feature.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.domain.Session
import com.sergio.myboxingapp.ui.dayLabel

/**
 * Una sesión del historial. Deslizándola hacia la izquierda se borra; debajo aparece el fondo
 * rojo con la papelera mientras se desliza.
 */
@Composable
fun SessionHistoryRow(session: Session, onDelete: (Session) -> Unit, modifier: Modifier = Modifier) {
    val swipeState = rememberSwipeToDismissBoxState()
    SwipeToDismissBox(
        state = swipeState,
        modifier = modifier,
        // Solo de derecha a izquierda: el gesto habitual de "borrar" en Android.
        enableDismissFromStartToEnd = false,
        onDismiss = { onDelete(session) },
        backgroundContent = { DeleteBackground() },
    ) {
        SessionCard(session)
    }
}

@Composable
private fun DeleteBackground() {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_delete),
            contentDescription = stringResource(R.string.stats_delete_session),
            tint = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

@Composable
private fun SessionCard(session: Session) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(dayLabel(session.date), style = MaterialTheme.typography.titleSmall)
                Text(session.comboName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = pluralStringResource(R.plurals.stats_session_detail, session.totalPunches, session.totalPunches, session.durationMinutes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = if (session.completed) "✅" else "⏹",
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}
