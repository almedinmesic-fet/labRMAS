package ba.untz.attendance1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.untz.attendance1.ui.theme.Attendance1Theme
import coil3.compose.AsyncImage

@Composable
fun StudentsRoute(
    modifier: Modifier = Modifier
) {
    val viewModel: StudentsViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    StudentsScreen(
        state = state,
        onRetry = viewModel::load,
        modifier = modifier
    )
}

@Composable
fun StudentsScreen(
    state: StudentsUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        is StudentsUiState.Loading -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier.fillMaxSize()
            ) {
                CircularProgressIndicator()
            }
        }

        is StudentsUiState.Error -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onRetry) {
                    Text(text = "Try again")
                }
            }
        }

        is StudentsUiState.Success -> {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = modifier.fillMaxSize()
            ) {
                item {
                    Text(
                        text = "Students (${state.students.size})",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                items(
                    items = state.students,
                    key = { it.id }
                ) { student ->
                    StudentRow(student = student)
                }
            }
        }
    }
}

@Composable
fun StudentRow(
    student: StudentDto,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            AsyncImage(
                model = student.photoUrl,
                contentDescription = student.name,
                placeholder = ColorPainter(Color.LightGray),
                error = ColorPainter(Color(0xFFE57373)),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${student.index} · year ${student.year}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "Students - Loading", showBackground = true)
@Composable
fun StudentsLoadingPreview() {
    Attendance1Theme {
        Surface {
            StudentsScreen(
                state = StudentsUiState.Loading,
                onRetry = {}
            )
        }
    }
}

@Preview(name = "Students - Success", showBackground = true)
@Composable
fun StudentsSuccessPreview() {
    val sampleList = listOf(
        StudentDto(1, "Amina Bajrektarević", "IB101", 2, ""),
        StudentDto(2, "Amir Imširović", "IB102", 2, ""),
        StudentDto(3, "Faris Ćosić", "IB103", 2, "")
    )
    Attendance1Theme {
        Surface {
            StudentsScreen(
                state = StudentsUiState.Success(sampleList),
                onRetry = {}
            )
        }
    }
}

@Preview(name = "Students - Error", showBackground = true)
@Composable
fun StudentsErrorPreview() {
    Attendance1Theme {
        Surface {
            StudentsScreen(
                state = StudentsUiState.Error("No internet or the server is not responding."),
                onRetry = {}
            )
        }
    }
}