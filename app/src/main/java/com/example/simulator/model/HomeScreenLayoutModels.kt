package com.example.simulator.model

enum class HomeGridDensity(
    val columns: Int,
    val label: String,
    val subtitle: String
) {
    COZY_3(3, "3× Cozy", "Larger icons & labels"),
    BALANCED_4(4, "4× Balanced", "Classic phone grid"),
    COMPACT_5(5, "5× Dense", "Fit more apps per row");

    companion object {
        fun fromColumns(columns: Int): HomeGridDensity =
            entries.firstOrNull { it.columns == columns } ?: BALANCED_4
    }
}

enum class HomeGridSizePreset(
    val columns: Int,
    val rows: Int,
    val label: String,
    val subtitle: String
) {
    COZY_3X4(3, 4, "3×4", "Cozy & spacious"),
    CLASSIC_4X4(4, 4, "4×4", "Classic balanced"),
    BALANCED_4X5(4, 5, "4×5", "Standard phone"),
    COMPACT_5X5(5, 5, "5×5", "Dense grid"),
    ULTRA_5X6(5, 6, "5×6", "Maximum apps");

    val capacity: Int
        get() = columns * rows

    companion object {
        fun matching(columns: Int, rows: Int): HomeGridSizePreset? =
            entries.firstOrNull { it.columns == columns && it.rows == rows }
    }
}

enum class HomeIconPack(
    val label: String,
    val subtitle: String
) {
    CLASSIC_SQUIRCLE("Classic", "Vibrant gradient squircles"),
    CIRCLE_PIXEL("Pixel Round", "Clean circular badges"),
    MATERIAL_MONET("Material You", "Adaptive tonal themed"),
    GLASS_FROST("Frosted Glass", "Translucent glass & glow"),
    NEON_DARK("Neon Cyber", "Obsidian core & neon rim"),
    MINIMAL_OUTLINE("Minimal Mono", "Crisp monochrome outline");

    companion object {
        fun fromName(name: String?): HomeIconPack =
            entries.firstOrNull { it.name == name } ?: CLASSIC_SQUIRCLE
    }
}

enum class HomeIconSize(
    val label: String,
    val scaleFactor: Float
) {
    SMALL("Small", 0.88f),
    MEDIUM("Standard", 1.0f),
    LARGE("Large", 1.12f);

    companion object {
        fun fromName(name: String?): HomeIconSize =
            entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}

enum class HomeWidgetType(
    val title: String,
    val subtitle: String,
    val supportsCompact: Boolean = true
) {
    CLOCK_THEME(
        title = "Clock & Theme",
        subtitle = "Live clock, date, 12/24h switch & Dark/Light toggle"
    ),
    TELEMETRY_STATUS(
        title = "Battery & Network",
        subtitle = "Live charge %, network state & Battery Saver toggle"
    ),
    QUICK_SEARCH(
        title = "Quick Web Search",
        subtitle = "Type a query to launch Chrome or jump to App Drawer"
    ),
    QUICK_NOTES(
        title = "Quick Checklist",
        subtitle = "Interactive tasks right on your home screen"
    ),
    MEDIA_CONTROLS(
        title = "Focus Audio Player",
        subtitle = "Play/pause ambient tracks & adjust device volume"
    ),
    CALENDAR_AGENDA(
        title = "Today's Agenda",
        subtitle = "Upcoming schedule preview with 1-tap Calendar"
    ),
    SYSTEM_TOOLS(
        title = "Device Tools",
        subtitle = "Quick Status, Region, Frame & Shade shortcuts"
    )
}

data class HomeWidgetPlacement(
    val type: HomeWidgetType,
    val isCompact: Boolean = false
)

data class HomeQuickTask(
    val id: String,
    val text: String,
    val isDone: Boolean = false
)

data class HomeScreenLayoutState(
    val gridColumns: Int = 4,
    val gridRows: Int = 5,
    val showIconLabels: Boolean = true,
    val iconPack: HomeIconPack = HomeIconPack.CLASSIC_SQUIRCLE,
    val iconSize: HomeIconSize = HomeIconSize.MEDIUM,
    val widgets: List<HomeWidgetPlacement> = defaultWidgets,
    val gridApps: List<VirtualAppId> = defaultGridApps,
    val dockApps: List<VirtualAppId> = defaultDockApps,
    val quickTasks: List<HomeQuickTask> = defaultQuickTasks
) {
    val maxGridSlots: Int
        get() = (gridColumns.coerceIn(HomeLayoutReducer.MIN_COLUMNS, HomeLayoutReducer.MAX_COLUMNS) *
            gridRows.coerceIn(HomeLayoutReducer.MIN_ROWS, HomeLayoutReducer.MAX_ROWS))
            .coerceAtMost(HomeLayoutReducer.MAX_GRID_APPS)

    companion object {
        val defaultWidgets: List<HomeWidgetPlacement> = listOf(
            HomeWidgetPlacement(HomeWidgetType.CLOCK_THEME, isCompact = false),
            HomeWidgetPlacement(HomeWidgetType.TELEMETRY_STATUS, isCompact = false)
        )

        val defaultGridApps: List<VirtualAppId> = listOf(
            VirtualAppId.YOUTUBE,
            VirtualAppId.PLAY_STORE,
            VirtualAppId.ROBLOX,
            VirtualAppId.CALCULATOR,
            VirtualAppId.GALLERY,
            VirtualAppId.NOTES,
            VirtualAppId.MAPS,
            VirtualAppId.SETTINGS
        )

        val defaultDockApps: List<VirtualAppId> = listOf(
            VirtualAppId.PHONE,
            VirtualAppId.MESSAGES,
            VirtualAppId.CHROME,
            VirtualAppId.CAMERA
        )

        val defaultQuickTasks: List<HomeQuickTask> = listOf(
            HomeQuickTask("task_1", "Customize home widgets", isDone = false),
            HomeQuickTask("task_2", "Try gesture navigation", isDone = true),
            HomeQuickTask("task_3", "Check Play Store updates", isDone = false)
        )
    }
}

object HomeLayoutReducer {
    const val MIN_COLUMNS = 3
    const val MAX_COLUMNS = 5
    const val MIN_ROWS = 4
    const val MAX_ROWS = 6
    const val MAX_GRID_APPS = 22
    const val MAX_DOCK_APPS = 5
    const val MAX_QUICK_TASKS = 6

    fun setGridColumns(state: HomeScreenLayoutState, columns: Int): HomeScreenLayoutState {
        val clamped = columns.coerceIn(MIN_COLUMNS, MAX_COLUMNS)
        val updated = state.copy(gridColumns = clamped)
        return updated.copy(gridApps = updated.gridApps.take(updated.maxGridSlots))
    }

    fun setGridRows(state: HomeScreenLayoutState, rows: Int): HomeScreenLayoutState {
        val clamped = rows.coerceIn(MIN_ROWS, MAX_ROWS)
        val updated = state.copy(gridRows = clamped)
        return updated.copy(gridApps = updated.gridApps.take(updated.maxGridSlots))
    }

    fun applyGridPreset(state: HomeScreenLayoutState, preset: HomeGridSizePreset): HomeScreenLayoutState {
        val updated = state.copy(
            gridColumns = preset.columns.coerceIn(MIN_COLUMNS, MAX_COLUMNS),
            gridRows = preset.rows.coerceIn(MIN_ROWS, MAX_ROWS)
        )
        return updated.copy(gridApps = updated.gridApps.take(updated.maxGridSlots))
    }

    fun setIconPack(state: HomeScreenLayoutState, pack: HomeIconPack): HomeScreenLayoutState =
        state.copy(iconPack = pack)

    fun setIconSize(state: HomeScreenLayoutState, size: HomeIconSize): HomeScreenLayoutState =
        state.copy(iconSize = size)

    fun toggleIconLabels(state: HomeScreenLayoutState): HomeScreenLayoutState =
        state.copy(showIconLabels = !state.showIconLabels)

    fun addAppToGrid(state: HomeScreenLayoutState, appId: VirtualAppId): HomeScreenLayoutState {
        if (appId in state.gridApps || state.gridApps.size >= state.maxGridSlots) return state
        return state.copy(gridApps = state.gridApps + appId)
    }

    fun removeAppFromGrid(state: HomeScreenLayoutState, appId: VirtualAppId): HomeScreenLayoutState =
        state.copy(gridApps = state.gridApps.filterNot { it == appId })

    fun moveGridApp(state: HomeScreenLayoutState, appId: VirtualAppId, delta: Int): HomeScreenLayoutState {
        val index = state.gridApps.indexOf(appId)
        if (index == -1) return state
        return reorderGridApp(state, index, index + delta)
    }

    fun reorderGridApp(
        state: HomeScreenLayoutState,
        fromIndex: Int,
        toIndex: Int
    ): HomeScreenLayoutState {
        if (fromIndex !in state.gridApps.indices) return state
        val clampedTo = toIndex.coerceIn(0, state.gridApps.lastIndex)
        if (fromIndex == clampedTo) return state
        val mutable = state.gridApps.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(clampedTo, moved)
        return state.copy(gridApps = mutable)
    }

    fun pinAppToDock(
        state: HomeScreenLayoutState,
        appId: VirtualAppId,
        replaceLastIfFull: Boolean = false
    ): HomeScreenLayoutState {
        if (appId in state.dockApps) return state
        return when {
            state.dockApps.size < MAX_DOCK_APPS -> state.copy(dockApps = state.dockApps + appId)
            replaceLastIfFull && state.dockApps.isNotEmpty() -> {
                state.copy(dockApps = state.dockApps.dropLast(1) + appId)
            }
            else -> state
        }
    }

    fun removeAppFromDock(state: HomeScreenLayoutState, appId: VirtualAppId): HomeScreenLayoutState =
        state.copy(dockApps = state.dockApps.filterNot { it == appId })

    fun moveDockApp(state: HomeScreenLayoutState, appId: VirtualAppId, delta: Int): HomeScreenLayoutState {
        val index = state.dockApps.indexOf(appId)
        if (index == -1) return state
        val target = (index + delta).coerceIn(0, state.dockApps.lastIndex)
        if (index == target) return state
        val mutable = state.dockApps.toMutableList()
        val moved = mutable.removeAt(index)
        mutable.add(target, moved)
        return state.copy(dockApps = mutable)
    }

    fun addWidget(
        state: HomeScreenLayoutState,
        type: HomeWidgetType,
        isCompact: Boolean = false
    ): HomeScreenLayoutState {
        if (state.widgets.any { it.type == type }) return state
        return state.copy(widgets = state.widgets + HomeWidgetPlacement(type, isCompact))
    }

    fun removeWidget(state: HomeScreenLayoutState, type: HomeWidgetType): HomeScreenLayoutState =
        state.copy(widgets = state.widgets.filterNot { it.type == type })

    fun moveWidget(state: HomeScreenLayoutState, type: HomeWidgetType, delta: Int): HomeScreenLayoutState {
        val index = state.widgets.indexOfFirst { it.type == type }
        if (index == -1) return state
        val target = (index + delta).coerceIn(0, state.widgets.lastIndex)
        if (index == target) return state
        val mutable = state.widgets.toMutableList()
        val moved = mutable.removeAt(index)
        mutable.add(target, moved)
        return state.copy(widgets = mutable)
    }

    fun toggleWidgetCompact(state: HomeScreenLayoutState, type: HomeWidgetType): HomeScreenLayoutState =
        state.copy(
            widgets = state.widgets.map { placement ->
                if (placement.type == type && type.supportsCompact) {
                    placement.copy(isCompact = !placement.isCompact)
                } else {
                    placement
                }
            }
        )

    fun toggleQuickTask(state: HomeScreenLayoutState, taskId: String): HomeScreenLayoutState =
        state.copy(
            quickTasks = state.quickTasks.map { task ->
                if (task.id == taskId) task.copy(isDone = !task.isDone) else task
            }
        )

    fun addQuickTask(state: HomeScreenLayoutState, text: String): HomeScreenLayoutState {
        val cleaned = text.trim().replace("|", " ").replace(";", " ").replace("~", " ")
        if (cleaned.isEmpty() || state.quickTasks.size >= MAX_QUICK_TASKS) return state
        val nextId = "task_${System.currentTimeMillis()}_${state.quickTasks.size}"
        return state.copy(
            quickTasks = state.quickTasks + HomeQuickTask(id = nextId, text = cleaned, isDone = false)
        )
    }

    fun removeQuickTask(state: HomeScreenLayoutState, taskId: String): HomeScreenLayoutState =
        state.copy(quickTasks = state.quickTasks.filterNot { it.id == taskId })

    fun sanitizeForInstalledApps(
        state: HomeScreenLayoutState,
        installedIds: Set<VirtualAppId>
    ): HomeScreenLayoutState = state.copy(
        gridApps = state.gridApps.filter { it in installedIds }.distinct().take(state.maxGridSlots),
        dockApps = state.dockApps.filter { it in installedIds }.distinct().take(MAX_DOCK_APPS)
    )

    fun encode(state: HomeScreenLayoutState): String {
        val widgetsPart = state.widgets.joinToString(",") { "${it.type.name}:${if (it.isCompact) "1" else "0"}" }
        val gridPart = state.gridApps.joinToString(",") { it.name }
        val dockPart = state.dockApps.joinToString(",") { it.name }
        val tasksPart = state.quickTasks.joinToString(";") { task ->
            val safeText = task.text.replace("|", " ").replace(";", " ").replace("~", " ")
            "${task.id}~${if (task.isDone) "1" else "0"}~$safeText"
        }
        return listOf(
            "v2",
            state.gridColumns.coerceIn(MIN_COLUMNS, MAX_COLUMNS).toString(),
            if (state.showIconLabels) "1" else "0",
            widgetsPart,
            gridPart,
            dockPart,
            tasksPart,
            state.gridRows.coerceIn(MIN_ROWS, MAX_ROWS).toString(),
            state.iconPack.name,
            state.iconSize.name
        ).joinToString("|")
    }

    fun decode(raw: String?): HomeScreenLayoutState {
        if (raw.isNullOrBlank()) return HomeScreenLayoutState()
        val parts = raw.split("|")
        val version = parts.firstOrNull()
        if (parts.size < 6 || (version != "v1" && version != "v2")) return HomeScreenLayoutState()

        val columns = parts[1].toIntOrNull()?.coerceIn(MIN_COLUMNS, MAX_COLUMNS) ?: 4
        val showLabels = parts[2] != "0"

        val widgets = if (parts[3].isBlank()) {
            emptyList()
        } else {
            parts[3].split(",").mapNotNull { token ->
                val seg = token.split(":")
                val type = HomeWidgetType.entries.firstOrNull { it.name == seg.firstOrNull() }
                    ?: return@mapNotNull null
                val compact = seg.getOrNull(1) == "1"
                HomeWidgetPlacement(type, compact)
            }.distinctBy { it.type }
        }

        val rows = if (version == "v2" && parts.size >= 8) {
            parts[7].toIntOrNull()?.coerceIn(MIN_ROWS, MAX_ROWS) ?: 5
        } else {
            5
        }
        val iconPack = if (version == "v2" && parts.size >= 9) {
            HomeIconPack.fromName(parts[8])
        } else {
            HomeIconPack.CLASSIC_SQUIRCLE
        }
        val iconSize = if (version == "v2" && parts.size >= 10) {
            HomeIconSize.fromName(parts[9])
        } else {
            HomeIconSize.MEDIUM
        }

        val maxSlots = (columns * rows).coerceAtMost(MAX_GRID_APPS)

        val gridApps = if (parts[4].isBlank()) {
            emptyList()
        } else {
            parts[4].split(",").mapNotNull { name ->
                VirtualAppId.entries.firstOrNull { it.name == name }
            }.distinct().take(maxSlots)
        }

        val dockApps = if (parts[5].isBlank()) {
            emptyList()
        } else {
            parts[5].split(",").mapNotNull { name ->
                VirtualAppId.entries.firstOrNull { it.name == name }
            }.distinct().take(MAX_DOCK_APPS)
        }

        val tasks = if (parts.size < 7 || parts[6].isBlank()) {
            HomeScreenLayoutState.defaultQuickTasks
        } else {
            parts[6].split(";").mapNotNull { entry ->
                val seg = entry.split("~")
                if (seg.size < 3) return@mapNotNull null
                val id = seg[0].ifBlank { return@mapNotNull null }
                val done = seg[1] == "1"
                val text = seg.drop(2).joinToString("~").trim()
                if (text.isBlank()) return@mapNotNull null
                HomeQuickTask(id = id, text = text, isDone = done)
            }.take(MAX_QUICK_TASKS)
        }

        return HomeScreenLayoutState(
            gridColumns = columns,
            gridRows = rows,
            showIconLabels = showLabels,
            iconPack = iconPack,
            iconSize = iconSize,
            widgets = widgets,
            gridApps = gridApps,
            dockApps = dockApps,
            quickTasks = tasks
        )
    }
}
