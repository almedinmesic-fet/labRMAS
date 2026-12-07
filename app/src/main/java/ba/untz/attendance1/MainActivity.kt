package ba.untz.attendance1

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.untz.attendance1.ui.theme.Attendance1Theme
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Lab6", "Activity onCreate")
        enableEdgeToEdge()
        setContent {
            Attendance1Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("Lab6", "Activity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("Lab6", "Activity onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("Lab6", "Activity onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("Lab6", "Activity onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("Lab6", "Activity onDestroy")
    }
}

@Composable
fun ProfessorRoute(
    lectureId: String,
    modifier: Modifier = Modifier
) {
    val viewModel: LectureViewModel = viewModel(key = lectureId) {
        LectureViewModel(lectureId)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ProfessorScreen(
        state = state,
        onOpen = viewModel::openWindow,
        onQueryChange = viewModel::setQuery,
        onOnlyLateChange = viewModel::setOnlyLate,
        onSave = viewModel::addCheckIn,
        modifier = modifier
    )
}

enum class StatusKind(val label: String) {
    ON_TIME("On time"),
    LATE("Late"),
    ABSENT("Absent")
}

fun StatusKind.toStatus(lateMinutes: Int): CheckInStatus {
    return when (this) {
        StatusKind.ON_TIME -> CheckInStatus.OnTime
        StatusKind.LATE -> CheckInStatus.Late(lateMinutes)
        StatusKind.ABSENT -> CheckInStatus.Absent
    }
}

fun Window.startMinutes(): Int {
    return when (this) {
        Window.START -> 8 * 60
        Window.MIDDLE -> 10 * 60
        Window.END -> 11 * 60 + 30
    }
}

fun CheckIn.timeText(): String {
    if (status is CheckInStatus.Absent) return "—"

    val hours = minutes / 60
    val mins = minutes % 60
    return String.format(Locale.getDefault(), "%02d:%02d", hours, mins)
}

@Composable
fun CheckInStatus.color(): Color {
    return when (this) {
        CheckInStatus.OnTime -> MaterialTheme.colorScheme.primary
        is CheckInStatus.Late -> MaterialTheme.colorScheme.error
        CheckInStatus.Absent -> MaterialTheme.colorScheme.outline
    }
}

@Composable
fun AttendanceSummary(
    checkIns: List<CheckIn>,
    modifier: Modifier = Modifier
) {
    val onTimeCount = checkIns.count { it.status is CheckInStatus.OnTime }
    val lateCount = checkIns.count { it.status is CheckInStatus.Late }
    val absentCount = checkIns.count { it.status is CheckInStatus.Absent }

    Text(
        text = "On time: $onTimeCount · Late: $lateCount · Absent: $absentCount",
        modifier = modifier
    )
}

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text("Search student") },
        placeholder = { Text("e.g. Amir") },
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun LateOnlySwitch(
    onlyLate: Boolean,
    onOnlyLateChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = onlyLate,
                role = Role.Switch,
                onValueChange = onOnlyLateChange
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Only late",
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = onlyLate,
            onCheckedChange = null
        )
    }
}

@Composable
fun StatusPicker(
    selected: StatusKind,
    onSelect: (StatusKind) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.selectableGroup()) {
        StatusKind.entries.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (option == selected),
                        onClick = { onSelect(option) },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (option == selected),
                    onClick = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = option.label)
            }
        }
    }
}

@Composable
fun LateMinutesSlider(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = if (enabled) "Late: $minutes min" else "Late: —",
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(
            value = minutes.toFloat(),
            onValueChange = { onMinutesChange(it.roundToInt()) },
            valueRange = 5f..60f,
            steps = 10,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ManualCheckInForm(
    window: Window,
    existing: List<CheckIn>,
    onSave: (CheckIn) -> Unit,
    modifier: Modifier = Modifier
) {
    var index by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var statusKind by rememberSaveable { mutableStateOf(StatusKind.ON_TIME) }
    var lateMinutes by rememberSaveable { mutableIntStateOf(5) }
    var confirmed by rememberSaveable { mutableStateOf(false) }

    val trimmedIndex = index.trim()
    val trimmedName = name.trim()

    val indexValid = Regex("IB\\d{3}").matches(trimmedIndex)
    val indexError = trimmedIndex.isNotEmpty() && !indexValid

    val nameValid = trimmedName.contains(" ")
    val nameError = trimmedName.isNotEmpty() && !nameValid

    val formValid = indexValid && nameValid && confirmed

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Manual check-in · ${window.label}",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = index,
            onValueChange = { index = it.uppercase() },
            label = { Text("Index") },
            placeholder = { Text("e.g. IB107") },
            singleLine = true,
            isError = indexError,
            supportingText = if (indexError) {
                { Text("Format: IB + 3 digits") }
            } else null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("First and last name") },
            placeholder = { Text("e.g. Tarik Hodžić") },
            singleLine = true,
            isError = nameError,
            supportingText = if (nameError) {
                { Text("Enter first and last name") }
            } else null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        StatusPicker(
            selected = statusKind,
            onSelect = { statusKind = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        LateMinutesSlider(
            minutes = lateMinutes,
            onMinutesChange = { lateMinutes = it },
            enabled = (statusKind == StatusKind.LATE)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = confirmed,
                    role = Role.Checkbox,
                    onValueChange = { confirmed = it }
                )
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = confirmed,
                onCheckedChange = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Confirmed in person")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val calculatedMinutes = when (statusKind) {
                    StatusKind.ON_TIME -> window.startMinutes()
                    StatusKind.LATE -> window.startMinutes() + lateMinutes
                    StatusKind.ABSENT -> 0
                }
                val newCheckIn = CheckIn(
                    student = Student(trimmedIndex, trimmedName),
                    window = window,
                    minutes = calculatedMinutes,
                    status = statusKind.toStatus(lateMinutes)
                )
                onSave(newCheckIn)

                index = ""
                name = ""
                statusKind = StatusKind.ON_TIME
                lateMinutes = 5
                confirmed = false
            },
            enabled = formValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Add check-in")
        }
    }
}

@Composable
fun Avatar(
    initials: String,
    modifier: Modifier = Modifier,
    showLateBadge: Boolean = false
) {
    Box(modifier = modifier) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        ) {
            Text(
                text = initials,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        if (showLateBadge) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error)
                    .align(Alignment.BottomEnd)
            )
        }
    }
}

@Composable
fun StatusBadge(
    status: CheckInStatus,
    modifier: Modifier = Modifier
) {
    Text(
        text = status.label(),
        color = status.color(),
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
fun CheckInRow(
    checkIn: CheckIn,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(all = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(
            initials = checkIn.student.initials(),
            showLateBadge = checkIn.status is CheckInStatus.Late
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = checkIn.student.name,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            StatusBadge(status = checkIn.status)
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = checkIn.timeText(),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun CheckInCard(
    checkIn: CheckIn,
    allCheckIns: List<CheckIn>,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        CheckInRow(checkIn = checkIn)

        if (expanded) {
            Column(modifier = Modifier.padding(start = 64.dp, bottom = 8.dp)) {
                val studentCheckIns = allCheckIns.filter { it.student.id == checkIn.student.id }

                studentCheckIns.forEach { item ->
                    Text(
                        text = "${item.window.label}: ${item.status.label()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WindowControls(
    openWindow: Window?,
    onOpen: (Window) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(text = "Open: ${openWindow?.label ?: "none"}")

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            Window.entries.forEach { w ->
                Button(
                    onClick = {
                        onOpen(w)
                        Log.d("RMAS", "now: ${w.label}")
                    },
                    enabled = openWindow != w,
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Text(text = w.label)
                }
            }
        }
    }
}

@Composable
fun ProfessorScreen(
    state: LectureUiState,
    onOpen: (Window) -> Unit,
    onQueryChange: (String) -> Unit,
    onOnlyLateChange: (Boolean) -> Unit,
    onSave: (CheckIn) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Lecture ${state.lecture.number} · ${state.lecture.title}",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        WindowControls(
            openWindow = state.openWindow,
            onOpen = onOpen
        )

        if (state.openWindow != null) {
            AttendanceSummary(
                checkIns = state.inWindow,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            SearchField(
                query = state.query,
                onQueryChange = onQueryChange,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            LateOnlySwitch(
                onlyLate = state.onlyLate,
                onOnlyLateChange = onOnlyLateChange,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (state.shown.isEmpty()) {
                Text(
                    text = "No check-ins match the filter",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            } else {
                Column {
                    state.shown.forEach { checkIn ->
                        CheckInCard(
                            checkIn = checkIn,
                            allCheckIns = state.checkIns
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            ManualCheckInForm(
                window = state.openWindow,
                existing = state.checkIns,
                onSave = onSave,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        } else {
            Text(
                text = "Open a window to see check-ins",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Preview(name = "ProfessorScreen - Closed", showBackground = true)
@Composable
fun ProfessorScreenClosedPreview() {
    Attendance1Theme {
        Surface {
            ProfessorScreen(
                state = LectureUiState(
                    lecture = sampleLectures.last(),
                    openWindow = null,
                    checkIns = sampleCheckIns
                ),
                onOpen = {},
                onQueryChange = {},
                onOnlyLateChange = {},
                onSave = {}
            )
        }
    }
}

@Preview(name = "ProfessorScreen - Middle Only Late", showBackground = true)
@Composable
fun ProfessorScreenMiddleOnlyLatePreview() {
    Attendance1Theme {
        Surface {
            ProfessorScreen(
                state = LectureUiState(
                    lecture = sampleLectures.last(),
                    openWindow = Window.MIDDLE,
                    checkIns = sampleCheckIns,
                    onlyLate = true
                ),
                onOpen = {},
                onQueryChange = {},
                onOnlyLateChange = {},
                onSave = {}
            )
        }
    }
}