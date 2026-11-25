package com.pkg.daysprint

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pkg.daysprint.data.TaskEntity
import com.pkg.daysprint.ui.TaskViewModel
import com.pkg.daysprint.ui.components.BottomNavBar
import com.pkg.daysprint.ui.components.ScreenTab
import com.pkg.daysprint.ui.screens.AddTaskSheet
import com.pkg.daysprint.ui.screens.HabitsScreen
import com.pkg.daysprint.ui.screens.InsightsScreen
import com.pkg.daysprint.ui.screens.TodayDashboardScreen
import com.pkg.daysprint.ui.theme.DaySprintTheme
import android.graphics.Color as AndroidColor

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val initialDark = prefs.getBoolean(KEY_IS_DARK_THEME, true)

        enableEdgeToEdge(
            statusBarStyle = if (initialDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            },
            navigationBarStyle = if (initialDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(
                    AndroidColor.argb(0xe6, 0xFF, 0xFF, 0xFF),
                    AndroidColor.argb(0x80, 0x1b, 0x1b, 0x1b),
                )
            },
        )
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            val context = LocalContext.current
            var isDarkTheme by rememberSaveable { mutableStateOf(initialDark) }

            DisposableEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        AndroidColor.TRANSPARENT,
                        AndroidColor.TRANSPARENT,
                    ) { isDarkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        AndroidColor.argb(0xe6, 0xFF, 0xFF, 0xFF),
                        AndroidColor.argb(0x80, 0x1b, 0x1b, 0x1b),
                    ) { isDarkTheme },
                )
                onDispose {}
            }

            DaySprintTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    DaySprintApp(
                        onToggleTheme = {
                            val next = !isDarkTheme
                            isDarkTheme = next
                            context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                                .edit { putBoolean(KEY_IS_DARK_THEME, next) }
                        },
                    )
                }
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "daysprint_prefs"
        private const val KEY_IS_DARK_THEME = "is_dark_theme"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaySprintApp(
    viewModel: TaskViewModel = viewModel(),
    onToggleTheme: () -> Unit = {},
) {
    val colors = DaySprintTheme.colors
    var selectedTab by rememberSaveable { mutableStateOf(ScreenTab.TODAY) }
    var showAddTaskSheet by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<TaskEntity?>(null) }
    var taskToDelete by remember { mutableStateOf<TaskEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Main Active Screen Content
        when (selectedTab) {
            ScreenTab.TODAY -> {
                TodayDashboardScreen(
                    viewModel = viewModel,
                    onAddTaskClick = { showAddTaskSheet = true },
                    onEditTaskClick = { taskToEdit = it },
                    onDeleteTaskClick = { taskToDelete = it },
                    onToggleTheme = onToggleTheme,
                )
            }
            ScreenTab.HABITS -> {
                HabitsScreen(
                    viewModel = viewModel,
                    onAddHabitClick = { showAddTaskSheet = true },
                    onEditHabitClick = { taskToEdit = it },
                    onDeleteHabitClick = { taskToDelete = it },
                )
            }
            ScreenTab.INSIGHTS -> {
                InsightsScreen(
                    viewModel = viewModel,
                )
            }
        }

        // Floating Curved Bottom Navigation Bar
        Box(
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            BottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
            )
        }
    }

    // Modal Bottom Sheet for Add / Edit Task
    if (showAddTaskSheet || (taskToEdit != null)) {
        val sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )

        ModalBottomSheet(
            onDismissRequest = {
                showAddTaskSheet = false
                taskToEdit = null
            },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = colors.elevated,
            dragHandle = null,
        ) {
            AddTaskSheet(
                taskToEdit = taskToEdit,
                defaultIsDaily = (selectedTab == ScreenTab.HABITS),
                onDismiss = {
                    showAddTaskSheet = false
                    taskToEdit = null
                },
                onSaveTask = { title, category, description, priority, repeatInterval, dueDate, reminderTime, isReminderEnabled, isDaily, subtasks ->
                    val currentEditTask = taskToEdit
                    if (currentEditTask == null) {
                        viewModel.addTask(
                            title = title,
                            category = category,
                            description = description,
                            priority = priority,
                            repeatInterval = repeatInterval,
                            dueDate = dueDate,
                            reminderTime = reminderTime,
                            isReminderEnabled = isReminderEnabled,
                            isDaily = isDaily,
                            subtasks = subtasks,
                        )
                    } else {
                        viewModel.updateTask(
                            currentEditTask.copy(
                                title = title,
                                category = category,
                                description = description,
                                priority = priority,
                                repeatInterval = repeatInterval,
                                dueDate = dueDate,
                                reminderTime = reminderTime,
                                isReminderEnabled = isReminderEnabled,
                                isDaily = isDaily,
                                subtasks = subtasks,
                            ),
                        )
                    }
                    showAddTaskSheet = false
                    taskToEdit = null
                },
            )
        }
    }

    // Custom Styled Delete Confirmation Dialog
    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            containerColor = colors.elevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textPrimary,
            title = { Text("Delete Task") },
            text = { Text("Are you sure you want to delete \"${task.title}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTask(task)
                        taskToDelete = null
                    },
                ) {
                    Text("Delete", color = colors.redAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) {
                    Text("Cancel", color = colors.textPrimary)
                }
            },
        )
    }
}
