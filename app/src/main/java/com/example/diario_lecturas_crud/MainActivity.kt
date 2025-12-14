package com.example.diario_lecturas_crud

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.diario_lecturas_crud.db.EntriesDatabase
import com.example.diario_lecturas_crud.repository.DiaryRepository
import com.example.diario_lecturas_crud.ui.theme.DiariolecturascrudTheme
import com.example.diario_lecturas_crud.viewmodels.DiaryViewModel
import com.example.diario_lecturas_crud.viewmodels.DiaryViewModelFactory
import com.example.diario_lecturas_crud.viewmodels.Event
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.diario_lecturas_crud.db.models.Entry
import com.example.diario_lecturas_crud.states.DiaryState
import com.example.diario_lecturas_crud.utils.formatDate
import com.example.diario_lecturas_crud.viewmodels.UiEvent


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiariolecturascrudTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    DiaryApp()
                }
            }
        }
    }
}

@Composable
fun DiaryApp() {
    val context = LocalContext.current
    val db = EntriesDatabase.getInstance(context)
    val repository = DiaryRepository(db.diaryDao())

    val viewModel: DiaryViewModel = viewModel(
        factory = DiaryViewModelFactory(repository)
    )

    DiaryScreenSetup(viewModel)
}

@Composable
fun DiaryScreen(
    entries: List<Entry>,
    state: DiaryState,
    onEvent: (Event) -> Unit,
    modifier: Modifier
) {
    Column(modifier = modifier
        .fillMaxSize()
        .padding(16.dp)
    ) {

        LazyColumn {
            items(entries) { entry ->
                ListItem(
                    modifier = Modifier.clickable {
                        onEvent(Event.ReadEntry(entry.id!!))
                    },
                    headlineContent = {
                        Text(entry.bookTitle) },
                    supportingContent = {
                        Column {
                            Text(entry.authorName)
                            RatingDisplay(entry.rating)
                            Text(
                                text = formatDate(entry.timestamp),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    },
                    trailingContent = {
                        IconButton(
                            onClick = {
                                onEvent(Event.DeleteEntry(entry.id!!))
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    },
                    leadingContent = {
                        IconButton(
                            onClick = {
                                onEvent(Event.EditEntry(entry.id!!))
                            }
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar")
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }

    if (state.showDialog) {
        DiaryDialog(state = state, onEvent = onEvent)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryScreenSetup(
    viewModel: DiaryViewModel
) {
    val state by viewModel.state.observeAsState(DiaryState())
    val entries by viewModel.entries.observeAsState(emptyList())

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Diario de lecturas",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onEvent(Event.OpenDialog) }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva entrada")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        DiaryScreen(
            entries = entries,
            state = state,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun RatingSelector(
    rating: Int,
    onRatingSelected: (Int) -> Unit
) {
    Row {
        for (i in 1..5) {
            IconButton(onClick = { onRatingSelected(i) }) {
                Icon(
                    imageVector = if (i <= rating)
                        Icons.Filled.Star
                    else
                        Icons.Outlined.Star,
                    contentDescription = "Rating $i",
                    tint = if (i <= rating)
                        Color(0xFFFFC107)
                    else
                        Color.Gray
                )
            }
        }
    }
}


@Composable
fun RatingDisplay(rating: Int) {
    Row {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating)
                    Icons.Filled.Star
                else
                    Icons.Outlined.Star,
                contentDescription = "Calificación",
                tint = if (i <= rating) Color(0xFFFFC107) else Color.Gray
            )
        }
    }
}


@Composable
fun DiaryDialog(
    state: DiaryState,
    onEvent: (Event) -> Unit
) {
    Dialog(
        onDismissRequest = { onEvent(Event.CloseDialog) }
    ) {
        Surface {
            Column(modifier = Modifier.padding(16.dp)) {

                TextField(
                    value = state.bookTitle,
                    onValueChange = {
                        if (!state.readOnly) {
                            onEvent(Event.SetBookTitle(it))
                        }
                    },
                    enabled = !state.readOnly,
                    label = { Text("Título del libro") }
                )

                TextField(
                    value = state.authorName,
                    onValueChange = {
                        if (!state.readOnly) {
                            onEvent(Event.SetAuthorName(it))
                        }
                    },
                    enabled = !state.readOnly,
                    label = { Text("Autor") }
                )

                RatingSelector(
                    rating = state.rating,
                    onRatingSelected = {
                        if (!state.readOnly) {
                            onEvent(Event.SetRating(it))
                        }
                    }
                )

                TextField(
                    value = state.text,
                    onValueChange = {
                        if (!state.readOnly) {
                            onEvent(Event.SetText(it))
                        }
                    },
                    enabled = !state.readOnly,
                    label = { Text("Texto") }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { onEvent(Event.CloseDialog) }
                    ) {
                        Text("Cancelar")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (!state.readOnly) {
                        Button(
                            onClick = { onEvent(Event.SaveEntry) }
                        ) {
                            Text("Guardar")
                        }
                    }
                }
            }
        }
    }
}




