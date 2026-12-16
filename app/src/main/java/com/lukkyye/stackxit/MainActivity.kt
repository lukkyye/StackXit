package com.lukkyye.stackxit

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.lukkyye.stackxit.ui.theme.StackXitTheme
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.math.roundToInt

// Tipos de estructura disponibles
enum class StackMode(val label: String, val color: Color) {
    LIFO("LIFO", Color(0xFF1976D2)),         // Azul
    FIFO("FIFO", Color(0xFF388E3C)),         // Verde
    PRIORITY("Prioridad", Color(0xFFF57C00)) // Naranja
}

// Modelo de datos de cada elemento dentro de un archivo
data class StackItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val priority: Int = 2 // 1 = Alta, 2 = Media, 3 = Baja
)

// Archivo/Stack completo que se guarda de forma persistente
data class StackFile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val mode: StackMode,
    val withPriority: Boolean,
    val items: List<StackItem> = emptyList()
)

// Gestor de persistencia local usando SharedPreferences + JSON
object StackStorage {
    private const val PREFS_NAME = "stackxit_prefs"
    private const val KEY_STACKS = "saved_stacks_json"

    fun saveStacks(context: Context, stacks: List<StackFile>) {
        val jsonArray = JSONArray()
        stacks.forEach { stack ->
            val stackObj = JSONObject().apply {
                put("id", stack.id)
                put("name", stack.name)
                put("mode", stack.mode.name)
                put("withPriority", stack.withPriority)

                val itemsArray = JSONArray()
                stack.items.forEach { item ->
                    val itemObj = JSONObject().apply {
                        put("id", item.id)
                        put("title", item.title)
                        put("description", item.description)
                        put("priority", item.priority)
                    }
                    itemsArray.put(itemObj)
                }
                put("items", itemsArray)
            }
            jsonArray.put(stackObj)
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_STACKS, jsonArray.toString())
            .apply()
    }

    fun loadStacks(context: Context): List<StackFile> {
        val rawJson = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_STACKS, null) ?: return emptyList()

        val result = mutableListOf<StackFile>()
        try {
            val jsonArray = JSONArray(rawJson)
            for (i in 0 until jsonArray.length()) {
                val stackObj = jsonArray.getJSONObject(i)
                val itemsArray = stackObj.optJSONArray("items") ?: JSONArray()
                val itemsList = mutableListOf<StackItem>()

                for (j in 0 until itemsArray.length()) {
                    val itemObj = itemsArray.getJSONObject(j)
                    itemsList.add(
                        StackItem(
                            id = itemObj.optString("id", UUID.randomUUID().toString()),
                            title = itemObj.getString("title"),
                            description = itemObj.optString("description", ""),
                            priority = itemObj.optInt("priority", 2)
                        )
                    )
                }

                val modeStr = stackObj.optString("mode", StackMode.LIFO.name)
                val mode = runCatching { StackMode.valueOf(modeStr) }.getOrDefault(StackMode.LIFO)

                result.add(
                    StackFile(
                        id = stackObj.optString("id", UUID.randomUUID().toString()),
                        name = stackObj.getString("name"),
                        mode = mode,
                        withPriority = stackObj.optBoolean("withPriority", false),
                        items = itemsList
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StackXitTheme {
                StackXitApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun StackXitApp() {
    val context = LocalContext.current
    val savedStacks = remember {
        mutableStateListOf<StackFile>().apply {
            addAll(StackStorage.loadStacks(context))
        }
    }
    var activeStackId by remember { mutableStateOf<String?>(null) }

    val activeStack = savedStacks.find { it.id == activeStackId }

    if (activeStack == null) {
        HomeStacksScreen(
            stacks = savedStacks,
            onOpenStack = { stack ->
                activeStackId = stack.id
            },
            onCreateStack = { newStack ->
                savedStacks.add(0, newStack)
                StackStorage.saveStacks(context, savedStacks)
                activeStackId = newStack.id // Entra directo al archivo recién creado
            },
            onDeleteStack = { stackToDelete ->
                savedStacks.removeAll { it.id == stackToDelete.id }
                StackStorage.saveStacks(context, savedStacks)
            }
        )
    } else {
        StackWorkspaceScreen(
            stackFile = activeStack,
            onUpdateItems = { updatedItems ->
                val idx = savedStacks.indexOfFirst { it.id == activeStack.id }
                if (idx != -1) {
                    savedStacks[idx] = savedStacks[idx].copy(items = updatedItems)
                    StackStorage.saveStacks(context, savedStacks)
                }
            },
            onExit = { activeStackId = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeStacksScreen(
    stacks: List<StackFile>,
    onOpenStack: (StackFile) -> Unit,
    onCreateStack: (StackFile) -> Unit,
    onDeleteStack: (StackFile) -> Unit
) {
    var showCreateSheet by remember { mutableStateOf(false) }
    var stackPendingDelete by remember { mutableStateOf<StackFile?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "StackXit",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${stacks.size} archivo(s) guardados",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider()
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateSheet = true },
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.plussign),
                        contentDescription = "Nuevo archivo",
                        modifier = Modifier.size(18.dp)
                    )
                },
                text = { Text("Nuevo Stack") }
            )
        }
    ) { innerPadding ->
        if (stacks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No tienes archivos creados",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Presiona \"Nuevo Stack\" para configurar tu primera pila o cola.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 88.dp // Espacio libre para el botón flotante
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = stacks,
                    key = { it.id }
                ) { stack ->
                    SavedStackCard(
                        stack = stack,
                        onClick = { onOpenStack(stack) },
                        onDeleteClick = { stackPendingDelete = stack }
                    )
                }
            }
        }

        // Menú desplegable inferior (BottomSheet) para crear nuevo Stack
        if (showCreateSheet) {
            ModalBottomSheet(
                onDismissRequest = { showCreateSheet = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                CreateStackForm(
                    onCreateStack = { newStack ->
                        showCreateSheet = false
                        onCreateStack(newStack)
                    }
                )
            }
        }

        // Confirmación antes de eliminar un archivo guardado
        stackPendingDelete?.let { stack ->
            AlertDialog(
                onDismissRequest = { stackPendingDelete = null },
                title = { Text("Eliminar archivo") },
                text = { Text("¿Seguro que deseas eliminar "+"${stack.name}"+"? Se perderán sus ${stack.items.size} elementos.") },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteStack(stack)
                            stackPendingDelete = null
                        }
                    ) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { stackPendingDelete = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun SavedStackCard(
    stack: StackFile,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stack.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ModeBubble(text = stack.mode.label, color = stack.mode.color)
                    if (stack.withPriority) {
                        ModeBubble(
                            text = StackMode.PRIORITY.label,
                            color = StackMode.PRIORITY.color
                        )
                    }
                    Text(
                        text = "• ${stack.items.size} elem.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            TextButton(onClick = onDeleteClick) {
                Text(
                    text = "Borrar",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// Formulario desplegable de creación (el menú de configuración)
@Composable
fun CreateStackForm(onCreateStack: (StackFile) -> Unit) {
    var stackName by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf(StackMode.LIFO) }
    var hasPriority by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = "Nuevo archivo / estructura",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Elige el comportamiento de tu lista",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = stackName,
            onValueChange = { stackName = it },
            label = { Text("Nombre del archivo / stack") },
            placeholder = { Text("Ej. Tareas Urgentes") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Tipo de estructura",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedMode == StackMode.LIFO,
                onClick = { selectedMode = StackMode.LIFO },
                label = { Text("LIFO (Pila)") }
            )
            FilterChip(
                selected = selectedMode == StackMode.FIFO,
                onClick = { selectedMode = StackMode.FIFO },
                label = { Text("FIFO (Cola)") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Reglas adicionales",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))

        FilterChip(
            selected = hasPriority,
            onClick = { hasPriority = !hasPriority },
            label = { Text("Con Prioridad") }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val finalName = stackName.trim().ifEmpty { "Sin título" }
                onCreateStack(
                    StackFile(
                        name = finalName,
                        mode = selectedMode,
                        withPriority = hasPriority
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Crear y entrar")
        }
    }
}

@Composable
fun StackWorkspaceScreen(
    stackFile: StackFile,
    onUpdateItems: (List<StackItem>) -> Unit,
    onExit: () -> Unit
) {
    val stackItems = remember(stackFile.id) {
        mutableStateListOf<StackItem>().apply { addAll(stackFile.items) }
    }
    var showPushDialog by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }
    var itemBeingEdited by remember { mutableStateOf<StackItem?>(null) }

    // Guarda automáticamente cada vez que cambia la lista
    fun syncChanges() {
        onUpdateItems(stackItems.toList())
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            StackTopBar(stackFile = stackFile, onBackClick = onExit)
        },
        bottomBar = {
            // Barra inferior con altura recomendada de 76.dp + padding seguro de navegación
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 3.dp
            ) {
                NavigationBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(76.dp),
                    windowInsets = WindowInsets(0.dp)
                ) {
                    AppOptions.entries.forEach { option ->
                        val isEditButton = option == AppOptions.EDIT
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    painter = painterResource(option.icon),
                                    contentDescription = option.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = if (isEditButton && isEditMode) "Listo" else option.label,
                                    fontSize = 12.sp
                                )
                            },
                            selected = isEditButton && isEditMode,
                            onClick = {
                                when (option) {
                                    AppOptions.REMOVE -> {
                                        if (stackItems.isNotEmpty()) {
                                            stackItems.removeAt(0)
                                            syncChanges()
                                        }
                                    }
                                    AppOptions.ADD -> {
                                        isEditMode = false
                                        showPushDialog = true
                                    }
                                    AppOptions.EDIT -> {
                                        isEditMode = !isEditMode
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        StackList(
            items = stackItems,
            showPriority = stackFile.withPriority,
            isEditMode = isEditMode,
            onMoveItem = { fromIndex, toIndex ->
                if (fromIndex in stackItems.indices && toIndex in stackItems.indices) {
                    val movedItem = stackItems.removeAt(fromIndex)
                    stackItems.add(toIndex, movedItem)
                    syncChanges()
                }
            },
            onItemClick = { clickedItem ->
                itemBeingEdited = clickedItem
            },
            modifier = Modifier.padding(innerPadding)
        )

        if (showPushDialog) {
            ItemFormDialog(
                dialogTitle = "Nuevo elemento (Push)",
                confirmButtonText = "Agregar",
                withPriority = stackFile.withPriority,
                onDismiss = { showPushDialog = false },
                onConfirm = { title, description, priority ->
                    val newItem = StackItem(
                        title = title,
                        description = description,
                        priority = priority
                    )
                    insertItemByConfig(stackItems, newItem, stackFile)
                    syncChanges()
                    showPushDialog = false
                }
            )
        }

        itemBeingEdited?.let { currentItem ->
            ItemFormDialog(
                dialogTitle = "Editar elemento",
                confirmButtonText = "Guardar",
                initialTitle = currentItem.title,
                initialDescription = currentItem.description,
                initialPriority = currentItem.priority,
                withPriority = stackFile.withPriority,
                onDismiss = { itemBeingEdited = null },
                onConfirm = { newTitle, newDescription, newPriority ->
                    val index = stackItems.indexOfFirst { it.id == currentItem.id }
                    if (index != -1) {
                        stackItems[index] = currentItem.copy(
                            title = newTitle,
                            description = newDescription,
                            priority = newPriority
                        )
                        syncChanges()
                    }
                    itemBeingEdited = null
                }
            )
        }
    }
}

fun insertItemByConfig(
    list: MutableList<StackItem>,
    newItem: StackItem,
    stackFile: StackFile
) {
    if (!stackFile.withPriority) {
        if (stackFile.mode == StackMode.LIFO) {
            list.add(0, newItem)
        } else {
            list.add(newItem)
        }
    } else {
        if (stackFile.mode == StackMode.LIFO) {
            val index = list.indexOfFirst { it.priority >= newItem.priority }
            if (index == -1) list.add(newItem) else list.add(index, newItem)
        } else {
            val index = list.indexOfFirst { it.priority > newItem.priority }
            if (index == -1) list.add(newItem) else list.add(index, newItem)
        }
    }
}

@Composable
fun StackTopBar(stackFile: StackFile, onBackClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    TextButton(
                        onClick = onBackClick,
                        contentPadding = PaddingValues(end = 8.dp)
                    ) {
                        Text("←", fontSize = 18.sp)
                    }
                    Text(
                        text = stackFile.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ModeBubble(text = stackFile.mode.label, color = stackFile.mode.color)

                    if (stackFile.withPriority) {
                        ModeBubble(
                            text = StackMode.PRIORITY.label,
                            color = StackMode.PRIORITY.color
                        )
                    }
                }
            }
            HorizontalDivider()
        }
    }
}

@Composable
fun ModeBubble(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ItemFormDialog(
    dialogTitle: String,
    confirmButtonText: String,
    initialTitle: String = "",
    initialDescription: String = "",
    initialPriority: Int = 2,
    withPriority: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var description by remember { mutableStateOf(initialDescription) }
    var priority by remember { mutableIntStateOf(initialPriority) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = dialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (withPriority) {
                    Text(
                        text = "Nivel de prioridad:",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1 to "Alta", 2 to "Media", 3 to "Baja").forEach { (level, label) ->
                            FilterChip(
                                selected = priority == level,
                                onClick = { priority = level },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title.trim(), description.trim(), priority)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text(confirmButtonText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun StackList(
    items: List<StackItem>,
    showPriority: Boolean,
    isEditMode: Boolean,
    onMoveItem: (Int, Int) -> Unit,
    onItemClick: (StackItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var draggedItemId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(
            items = items,
            key = { _, item -> item.id }
        ) { _, item ->
            val isDragging = item.id == draggedItemId
            var itemHeightPx by remember { mutableFloatStateOf(0f) }

            StackItemBox(
                item = item,
                showPriority = showPriority,
                isEditMode = isEditMode,
                isDragging = isDragging,
                dragOffsetY = if (isDragging) dragOffsetY else 0f,
                onSizeChanged = { height -> itemHeightPx = height.toFloat() },
                onClick = { onItemClick(item) },
                onDragStart = {
                    draggedItemId = item.id
                    dragOffsetY = 0f
                },
                onDrag = { deltaY ->
                    dragOffsetY += deltaY
                    val currentIdx = items.indexOfFirst { it.id == draggedItemId }
                    if (currentIdx != -1 && itemHeightPx > 0f) {
                        val threshold = itemHeightPx * 0.6f
                        if (dragOffsetY > threshold && currentIdx < items.lastIndex) {
                            onMoveItem(currentIdx, currentIdx + 1)
                            dragOffsetY -= itemHeightPx
                        } else if (dragOffsetY < -threshold && currentIdx > 0) {
                            onMoveItem(currentIdx, currentIdx - 1)
                            dragOffsetY += itemHeightPx
                        }
                    }
                },
                onDragEnd = {
                    draggedItemId = null
                    dragOffsetY = 0f
                }
            )
        }
    }
}

@Composable
fun StackItemBox(
    item: StackItem,
    showPriority: Boolean,
    isEditMode: Boolean,
    isDragging: Boolean,
    dragOffsetY: Float,
    onSizeChanged: (Int) -> Unit,
    onClick: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 1f else 0f)
            .offset { IntOffset(0, dragOffsetY.roundToInt()) }
            .onSizeChanged { onSizeChanged(it.height) }
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        border = if (isDragging) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
        colors = CardDefaults.cardColors(
            containerColor = if (isDragging) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isEditMode) {
                PlaylistDragHandle(
                    onDragStart = onDragStart,
                    onDrag = onDrag,
                    onDragEnd = onDragEnd
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (item.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (showPriority) {
                val (pText, pColor) = when (item.priority) {
                    1 -> "Alta" to Color(0xFFD32F2F)
                    2 -> "Media" to Color(0xFFF57C00)
                    else -> "Baja" to Color(0xFF388E3C)
                }
                ModeBubble(text = pText, color = pColor)
            }
        }
    }
}

@Composable
fun PlaylistDragHandle(
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    Column(
        modifier = Modifier
            .size(32.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { onDragStart() },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.y)
                    }
                )
            }
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
    }
}

enum class AppOptions(
    val label: String,
    val icon: Int,
) {
    REMOVE("Pop", R.drawable.dequeue_icon_menu_slide),
    ADD("Push", R.drawable.plussign),
    EDIT("Edit", R.drawable.edit),
}
