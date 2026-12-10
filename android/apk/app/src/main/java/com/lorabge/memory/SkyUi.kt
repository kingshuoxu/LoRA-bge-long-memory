package com.lorabge.memory

import android.graphics.Typeface
import android.graphics.fonts.Font
import android.graphics.fonts.FontFamily
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.zIndex
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.editableText
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setText
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily as ComposeFontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.launch

internal val Night = Color(0xFF070910)
internal val CanvasBg = Color(0xFF141416)
internal val Ink = Color(0xFFE8E8EA)
internal val Muted = Color(0xFF8E8E93)
internal val Accent = Color(0xFF7EC8C0)
internal val Accent2 = Color(0xFF7EC8C0)
internal val Gold = Color(0xFFE7C27A)
internal val Surface = Color(0xFF1C1C1F)
internal val SurfaceHi = Color(0xFF2C2C30)
internal val Hair = Color(0xFF343438)
internal val Glass = Color(0xC010141C)
internal val GlassLine = Color(0x33C6D6EE)
private val Pill = RoundedCornerShape(999.dp)
private val CardShape = RoundedCornerShape(16.dp)
private val BubbleShape = RoundedCornerShape(20.dp)
internal fun keepCjkUnits(text: String): String {
    return text
        .replace(Regex("(\\d)(?=[\\p{IsHan}])"), "$1\u2060")
        .replace(Regex("([\\p{IsHan}])(?=\\d)"), "$1\u2060")
}

private val CjkBreak = LineBreak(
    strategy = LineBreak.Strategy.HighQuality,
    strictness = LineBreak.Strictness.Strict,
    wordBreak = LineBreak.WordBreak.Phrase,
)

@Composable
internal fun skyAppName(lang: String): String {
    val zh = stringResource(R.string.app_name)
    val en = stringResource(R.string.app_name_en)
    return if (lang == "en") en else zh
}

enum class SkyTab { Chat, Consolidate, Nebula, Library }

data class SkyMessage(
    val role: String,
    val text: String,
    val expert: String? = null,
    val reason: String? = null,
    val noticed: Boolean = false,
    val sources: List<DocChip> = emptyList(),
    val correction: ChatCorrection? = null,
)

data class SkyExpert(val name: String, val facts: List<String>, val label: String = "")

data class SkyConversation(val id: String, val title: String)

data class PendingCorrection(val entity: String, val statement: String, val value: String)

data class SkyPending(
    val entity: String,
    val statement: String,
    val value: String,
    val question: String,
    val answer: String,
    val attr: String = "",
    val merged: Int = 1,
)

data class SkyBatchItem(val statement: String, val status: String, val merged: Int = 1)

data class SkyState(
    val lang: String = "zh",
    val tab: SkyTab = SkyTab.Chat,
    val training: Boolean = false,
    val status: String = "",
    val messages: List<SkyMessage> = emptyList(),
    val draft: String = "",
    val conversations: List<SkyConversation> = emptyList(),
    val currentTitle: String = "",
    val loss: List<Float> = emptyList(),
    val experts: List<SkyExpert> = emptyList(),
    val highlightExpert: String? = null,
    val entity: String = "",
    val statement: String = "",
    val value: String = "",
    val question: String = "",
    val answer: String = "",
    val force: Boolean = false,
    val note: String = "",
    val toast: String = "",
    val streaming: String = "",
    val generating: Boolean = false,
    val conversationId: String? = null,
    val sendAvailable: Boolean = true,
    val statusTop: Dp = 0.dp,
    val imeBottom: Dp = 0.dp,
    val navBottom: Dp = 0.dp,
    val settingsOpen: Boolean = false,
    val drawerOpen: Boolean = false,
    val backendMode: String = "auto",
    val backendLine: String = "",
    val wifiOnly: Boolean = false,
    val manifestUrl: String = "",
    val storageLabel: String = "",
    val versionName: String = "0.1.3",
    val nebulaJson: String = "",
    val recallJson: String = "",
    val recallBanner: String = "",
    val liveNebula: Boolean = false,
    val updatePhase: String = "",
    val updateVersion: String = "",
    val updateNotes: String = "",
    val updateMessage: String = "",
    val waitSeconds: Int = 0,
    val liveMotion: Boolean = false,
    val train: TrainSnapshot = TrainSnapshot(),
    val pendingFacts: List<String> = emptyList(),
    val rememberedFacts: List<String> = emptyList(),
    val libraryExperts: List<SkyExpert>? = null,
    val correctedFacts: List<String> = emptyList(),
    val pendingDrafts: List<SkyPending> = emptyList(),
    val batchItems: List<SkyBatchItem> = emptyList(),
    val editorOpen: Boolean = false,
    val nebulaCanvas: Boolean = false,
    val e2e: Boolean = false,
    val docs: List<DocRecord> = emptyList(),
    val docJob: DocJob = DocJob(),
    val docReview: List<DocPoint> = emptyList(),
    val docReviewTitle: String = "",
    val docReviewId: String = "",
    val passage: DocChip? = null,
    val deleteDocId: String = "",
    val deleteDocTitle: String = "",
)

sealed class SkyEvent {
    data class Lang(val lang: String) : SkyEvent()
    data class Tab(val tab: SkyTab) : SkyEvent()
    data class Draft(val text: String, val conversationId: String?) : SkyEvent()
    data class Send(val conversationId: String?) : SkyEvent()
    data class ResolveCorrection(val id: String, val confirm: Boolean) : SkyEvent()
    data class Field(val key: String, val text: String) : SkyEvent()
    data class Force(val on: Boolean) : SkyEvent()
    data object Train : SkyEvent()
    data object CancelTrain : SkyEvent()
    data class DeleteExpert(val name: String) : SkyEvent()
    data object NewChat : SkyEvent()
    data object ImportExperts : SkyEvent()
    data object ImportDocument : SkyEvent()
    data object CancelDoc : SkyEvent()
    data class ToggleDocPoint(val id: String) : SkyEvent()
    data object TrainDocPoints : SkyEvent()
    data object DismissDocReview : SkyEvent()
    data class OpenDoc(val id: String) : SkyEvent()
    data class DeleteDoc(val id: String) : SkyEvent()
    data object ConfirmDeleteDoc : SkyEvent()
    data object DismissDeleteDoc : SkyEvent()
    data class OpenPassage(val chip: DocChip) : SkyEvent()
    data object ClosePassage : SkyEvent()
    data object SelfCheck : SkyEvent()
    data class BackendMode(val mode: String) : SkyEvent()
    data object ExportDiagnostics : SkyEvent()
    data object OpenSettings : SkyEvent()
    data object CloseSettings : SkyEvent()
    data object OpenDrawer : SkyEvent()
    data object CloseDrawer : SkyEvent()
    data class OpenConversation(val id: String) : SkyEvent()
    data class WifiOnly(val on: Boolean) : SkyEvent()
    data class ManifestUrl(val url: String) : SkyEvent()
    data object ApplyManifest : SkyEvent()
    data object ClearModels : SkyEvent()
    data object DismissToast : SkyEvent()
    data object CheckUpdate : SkyEvent()
    data object StartUpdate : SkyEvent()
    data object DismissUpdate : SkyEvent()
    data class NebulaGl(val fallback: String) : SkyEvent()
    data class FocusPending(val statement: String) : SkyEvent()
    data class TrainPending(val statement: String) : SkyEvent()
    data object TrainAll : SkyEvent()
}

fun skyText(lang: String, key: String): String {
    val zh = mapOf(
        "chat" to "对话",
        "consolidate" to "巩固",
        "nebula" to "星云",
        "library" to "记忆库",
        "send" to "发送",
        "placeholder" to "发消息…",
        "memoryUsed" to "来源知识",
        "memoryNone" to "未使用记忆",
        "noticed" to "已记下，待巩固",
        "newChat" to "新对话",
        "chatHint" to "把想记住的话，说给这片星空",
        "greet" to "想记住什么？",
        "suggest1" to "我的猫叫咪咪",
        "suggest2" to "我是徐金朔",
        "suggest3" to "塔佐巴洛成立于1978年",
        "suggest4" to "佩莫的总部在哪里？",
        "confirm" to "确认并重新训练",
        "dismiss" to "先不改",
        "entity" to "实体",
        "statement" to "陈述句",
        "value" to "取值",
        "question" to "确认过的问句",
        "answer" to "回答",
        "force" to "立即训练",
        "train" to "确认并训练",
        "trainAll" to "全部训练",
        "batchQueued" to "排队中",
        "batchRunning" to "训练中",
        "batchDone" to "已完成",
        "batchFailed" to "失败",
        "batchWaiting" to "等待充电",
        "trainNow" to "现在训练",
        "retry" to "重试",
        "giveUp" to "放弃",
        "cancel" to "取消训练",
        "delete" to "删除",
        "loss" to "损失",
        "steps" to "步",
        "paused" to "训练中，星空暂停",
        "emptyNebula" to "还没有专家。巩固之后，事实会变成星。",
        "recall" to "刚才路由到这里",
        "import" to "导入已推送的专家",
        "selfCheck" to "路由自检",
        "backendAuto" to "自动",
        "backendGpu" to "强制 GPU",
        "backendCpu" to "强制 CPU",
        "exportDiag" to "导出诊断",
        "settings" to "设置",
        "close" to "关闭",
        "wifi" to "只在 Wi-Fi 下载",
        "manifest" to "自定义清单地址",
        "useUrl" to "用这个地址",
        "language" to "语言",
        "storage" to "已用空间",
        "clearModels" to "清除模型",
        "clearConfirm" to "再点一次，清除已下载的模型",
        "about" to "关于",
        "backend" to "推理后端",
        "conversations" to "对话",
        "emptyConv" to "还没有对话",
        "baseReady" to "基座已就绪",
        "baseMissing" to "基座未就绪",
        "bgeReady" to "bge 已就绪",
        "bgeMissing" to "bge 未就绪",
        "maliUnproven" to "这台 Mali 还没在独立进程里证明更快，先用 CPU。",
        "matchedFaster" to "GPU 与 CPU 一致，解码更快。",
        "matched" to "GPU 与 CPU 一致。",
        "noVulkan" to "没有 Vulkan 库。",
        "nativeCrash" to "图形后端异常过，已改用 CPU。设置里改成自动可再试 GPU。",
        "gpuTimeout" to "GPU 自检超时，已改用 CPU。",
        "usingCpu" to "正在使用 CPU。",
        "usingGpu" to "已强制使用 GPU。",
        "checkingGpu" to "正在检测图形后端。",
        "consolidating" to "巩固中",
        "copied" to "已复制",
        "stage.select" to "选择对话",
        "stage.extract" to "抽取事实",
        "stage.gate" to "写闸门",
        "stage.build" to "生成样本",
        "stage.train" to "训练 LoRA",
        "stage.recall" to "回忆检查",
        "stage.register" to "注册专家",
        "stage.done" to "完成",
        "stage.pending" to "说出一条事实后，会显示在这里",
        "factWrite" to "写入这条事实",
        "checkUpdate" to "检查更新",
        "updateReady" to "可以更新",
        "updateDownload" to "下载并安装",
        "updateLatest" to "已是最新版本",
        "updatePermission" to "请允许本应用安装未知来源应用，只需这一次。打开开关后回到这里再点下载并安装。",
        "updateInstalling" to "请在系统界面确认安装。模型和对话会保留。",
        "pendingHead" to "待巩固",
        "rememberedHead" to "已记住",
        "docs" to "文档",
        "importDoc" to "导入文档",
        "docEmpty" to "还没有导入的文档",
        "docReview" to "选择要巩固的重点",
        "docTrain" to "加入待巩固",
        "docSkip" to "先不加入",
        "docDeleteAsk" to "删除这份文档？索引和还没巩固的条目会去掉。已经巩固的记忆还留着。",
        "docKeep" to "留下",
        "docCancel" to "取消",
        "advanced" to "高级",
        "nebulaFallback" to "这台手机绘不出完整星云，已改用兼容画面。",
    )
    val en = mapOf(
        "chat" to "Chat",
        "consolidate" to "Consolidate",
        "nebula" to "Nebula",
        "library" to "Library",
        "send" to "Send",
        "placeholder" to "Message…",
        "memoryUsed" to "From memory",
        "memoryNone" to "No memory used",
        "noticed" to "Noted, not consolidated yet",
        "newChat" to "New chat",
        "chatHint" to "Tell this sky what you want to keep",
        "greet" to "What should we remember?",
        "suggest1" to "My cat is called Mimi",
        "suggest2" to "I am Xu Jinshuo",
        "suggest3" to "Tazobalo was founded in 1978",
        "suggest4" to "Where is Pemo based?",
        "confirm" to "Confirm and retrain",
        "dismiss" to "Not now",
        "entity" to "Entity",
        "statement" to "Statement",
        "value" to "Value",
        "question" to "Confirmed question",
        "answer" to "Answer",
        "force" to "Train now",
        "train" to "Confirm and train",
        "trainAll" to "Train all",
        "batchQueued" to "Queued",
        "batchRunning" to "Training",
        "batchDone" to "Done",
        "batchFailed" to "Failed",
        "batchWaiting" to "Waiting for charge",
        "trainNow" to "Train now",
        "retry" to "Retry",
        "giveUp" to "Leave it",
        "cancel" to "Cancel training",
        "delete" to "Delete",
        "loss" to "Loss",
        "steps" to "steps",
        "paused" to "Training, the sky is paused",
        "emptyNebula" to "No experts yet. After consolidation, facts become stars.",
        "recall" to "Last route landed here",
        "import" to "Import experts",
        "selfCheck" to "Route check",
        "backendAuto" to "Auto",
        "backendGpu" to "Force GPU",
        "backendCpu" to "Force CPU",
        "exportDiag" to "Export diagnostics",
        "settings" to "Settings",
        "close" to "Close",
        "wifi" to "Wi-Fi only",
        "manifest" to "Custom manifest URL",
        "useUrl" to "Use this URL",
        "language" to "Language",
        "storage" to "Storage used",
        "clearModels" to "Clear models",
        "clearConfirm" to "Tap again to delete downloaded models",
        "about" to "About",
        "backend" to "Inference backend",
        "conversations" to "Chats",
        "emptyConv" to "No conversations yet",
        "baseReady" to "Base ready",
        "baseMissing" to "Base missing",
        "bgeReady" to "bge ready",
        "bgeMissing" to "bge missing",
        "maliUnproven" to "This Mali GPU stays on CPU until an isolated test is faster.",
        "matchedFaster" to "GPU matched CPU and decodes faster.",
        "matched" to "GPU matches CPU.",
        "noVulkan" to "No Vulkan library.",
        "nativeCrash" to "The graphics backend failed and CPU is in use. Set Auto to try the GPU again.",
        "gpuTimeout" to "The GPU self-test timed out. Using CPU.",
        "usingCpu" to "Using CPU.",
        "usingGpu" to "GPU is forced.",
        "checkingGpu" to "Checking the graphics backend.",
        "consolidating" to "Consolidating",
        "copied" to "Copied",
        "stage.select" to "Choose conversations",
        "stage.extract" to "Extract facts",
        "stage.gate" to "Write gate",
        "stage.build" to "Build samples",
        "stage.train" to "Train LoRA",
        "stage.recall" to "Recall check",
        "stage.register" to "Register expert",
        "stage.done" to "Done",
        "stage.pending" to "A new fact shows up here",
        "factWrite" to "Write this fact",
        "checkUpdate" to "Check for updates",
        "updateReady" to "Update available",
        "updateDownload" to "Download and install",
        "updateLatest" to "Already up to date",
        "updatePermission" to "Allow this app to install unknown apps, just once. Turn the switch on, come back, and tap download and install.",
        "updateInstalling" to "Confirm the install. Models and chats stay.",
        "pendingHead" to "Waiting to consolidate",
        "rememberedHead" to "Already remembered",
        "docs" to "Documents",
        "importDoc" to "Import a document",
        "docEmpty" to "No documents yet",
        "docReview" to "Choose key points",
        "docTrain" to "Add to consolidate",
        "docSkip" to "Not now",
        "docDeleteAsk" to "Delete this document? The index and items not yet consolidated go away. Consolidated memory stays.",
        "docKeep" to "Keep",
        "docCancel" to "Cancel",
        "advanced" to "Advanced",
        "nebulaFallback" to "This phone can't draw the full nebula, so a compatible view is on.",
    )
    return (if (lang == "en") en else zh)[key] ?: key
}

@Composable
fun SkyFrame(state: SkyState, onEvent: (SkyEvent) -> Unit) {
    val sans = rememberSans()
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = CanvasBg,
            surface = Surface,
            primary = Accent,
            onBackground = Ink,
            onSurface = Ink,
        ),
        typography = Typography(
            bodyLarge = TextStyle(fontFamily = sans, fontSize = 16.sp, lineHeight = 24.sp, color = Ink),
            bodyMedium = TextStyle(fontFamily = sans, fontSize = 14.sp, lineHeight = 20.sp, color = Ink),
            titleLarge = TextStyle(fontFamily = sans, fontSize = 22.sp, lineHeight = 28.sp, color = Ink),
            labelLarge = TextStyle(fontFamily = sans, fontSize = 13.sp, color = Muted),
        ),
    ) {
        val top = if (state.statusTop > 0.dp) {
            state.statusTop
        } else {
            WindowInsets.statusBars.union(WindowInsets.displayCutout).asPaddingValues().calculateTopPadding()
        }
        val nav = if (state.navBottom > 0.dp) state.navBottom else WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val ime = if (state.imeBottom > 0.dp) state.imeBottom else WindowInsets.ime.asPaddingValues().calculateBottomPadding()
        val keyboard = ime > 0.dp
        val nebulaLive = state.liveNebula && state.tab == SkyTab.Nebula && !state.settingsOpen
        val immersive = state.tab == SkyTab.Nebula && !state.settingsOpen
        LaunchedEffect(state.toast) {
            if (state.toast.isBlank()) return@LaunchedEffect
            kotlinx.coroutines.delay(8000)
            onEvent(SkyEvent.DismissToast)
        }
        Box(Modifier.fillMaxSize().background(if (immersive) Night else CanvasBg)) {
            MilkyWay(paused = state.training || nebulaLive, rich = immersive && !nebulaLive)
            if (nebulaLive) {
                val nebulaMod = Modifier
                    .fillMaxSize()
                    .padding(top = top + 56.dp, bottom = if (keyboard) ime else nav + 64.dp)
                    .clipToBounds()
                if (state.nebulaCanvas) {
                    NebulaCanvas(
                        json = state.nebulaJson,
                        lang = state.lang,
                        animate = state.liveMotion && !state.training,
                        modifier = nebulaMod,
                    )
                } else {
                    NebulaHost(
                        json = state.nebulaJson,
                        recallJson = state.recallJson,
                        training = state.training,
                        lang = state.lang,
                        modifier = nebulaMod,
                        onOpenConversation = { onEvent(SkyEvent.OpenConversation(it)) },
                        onGl = { onEvent(SkyEvent.NebulaGl(it)) },
                    )
                }
            }
            if (nebulaLive && !state.settingsOpen) {
                TopBar(
                    state,
                    onEvent,
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .zIndex(1f)
                        .background(Brush.verticalGradient(listOf(Color(0xCC070910), Color(0x00070910))))
                        .padding(top = top),
                )
                if (!keyboard) {
                    Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().zIndex(1f)) {
                        BottomNav(state, nav, onEvent)
                    }
                }
            }
            if (!nebulaLive) {
                Column(Modifier.fillMaxSize().padding(top = top + 8.dp)) {
                    if (!state.settingsOpen) TopBar(state, onEvent)
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        if (!state.settingsOpen) {
                            Box(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
                                if (state.liveMotion) {
                                    AnimatedContent(
                                        targetState = state.tab,
                                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                                        label = "page",
                                        modifier = Modifier.fillMaxSize(),
                                    ) { tab ->
                                        SkyPage(state, tab, ime, onEvent)
                                    }
                                } else {
                                    SkyPage(state, state.tab, ime, onEvent)
                                }
                            }
                        }
                    }
                    if (!keyboard && !state.settingsOpen) {
                        BottomNav(state, nav, onEvent)
                    }
                }
            }
            if (state.updatePhase.isNotBlank() && state.updatePhase != "latest" && !state.settingsOpen) {
                UpdateCard(state, onEvent, Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = nav + 76.dp))
            }
            if (state.toast.isNotBlank() && !state.settingsOpen && state.updatePhase.isBlank() && state.tab != SkyTab.Chat) {
                val actionLift = if (state.tab == SkyTab.Consolidate) 88.dp else 0.dp
                Text(
                    state.toast,
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = nav + 72.dp + actionLift)
                        .fillMaxWidth()
                        .background(Surface, CardShape)
                        .clickable { onEvent(SkyEvent.DismissToast) }
                        .semantics { contentDescription = "toast" }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
            if (state.settingsOpen) Box(Modifier.fillMaxSize().zIndex(3f)) { SettingsPane(state, top, nav, onEvent) }
            if (state.drawerOpen) Box(Modifier.fillMaxSize().zIndex(3f)) { Drawer(state, top, onEvent) }
            if (state.docReview.isNotEmpty()) Box(Modifier.fillMaxSize().zIndex(4f)) { DocReviewPane(state, top, nav, onEvent) }
            if (state.passage != null) Box(Modifier.fillMaxSize().zIndex(5f)) { PassagePane(state, top, onEvent) }
            if (state.deleteDocId.isNotBlank()) Box(Modifier.fillMaxSize().zIndex(6f)) { DeleteDocPane(state, onEvent) }
        }
    }
}

@Composable
private fun SkyPage(state: SkyState, tab: SkyTab, ime: Dp, onEvent: (SkyEvent) -> Unit) {
    when (tab) {
        SkyTab.Chat -> key(state.conversationId) { ChatPane(state, ime, onEvent) }
        SkyTab.Consolidate -> ConsolidatePane(state, onEvent)
        SkyTab.Nebula -> NebulaFallback(state)
        SkyTab.Library -> LibraryPane(state, onEvent)
    }
}

@Composable
private fun TopBar(state: SkyState, onEvent: (SkyEvent) -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHapticFeedback.current
    val appName = skyAppName(state.lang)
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (state.tab == SkyTab.Chat) {
            SkyIcon("menu", Ink, Modifier.size(22.dp)
                .semantics { contentDescription = skyText(state.lang, "conversations") }
                .clickable { onEvent(SkyEvent.OpenDrawer) })
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                screenTitle(state, appName),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (state.training) {
                Text(
                    skyText(state.lang, "consolidating"),
                    color = Muted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        if (state.tab == SkyTab.Chat) {
            Box(
                Modifier
                    .size(40.dp)
                    .background(SurfaceHi, CircleShape)
                    .semantics { contentDescription = "newChat" }
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onEvent(SkyEvent.NewChat)
                    },
                contentAlignment = Alignment.Center,
            ) {
                SkyIcon("plus", Ink, Modifier.size(16.dp))
            }
            Spacer(Modifier.width(8.dp))
        }
        Box(
            Modifier
                .size(40.dp)
                .background(if (state.tab == SkyTab.Nebula) Color(0x661C1C1F) else SurfaceHi, CircleShape)
                .semantics { contentDescription = "settings" }
                .clickable { onEvent(SkyEvent.OpenSettings) },
            contentAlignment = Alignment.Center,
        ) {
            SkyIcon("gear", Ink, Modifier.size(18.dp))
        }
    }
}

private fun screenTitle(state: SkyState, appName: String): String {
    if (state.tab != SkyTab.Chat) return skyText(state.lang, tabKey(state.tab))
    val title = state.currentTitle.trim()
    if (title.isEmpty() || title == "新对话") return appName
    return title
}

private fun tabKey(tab: SkyTab): String = when (tab) {
    SkyTab.Chat -> "chat"
    SkyTab.Consolidate -> "consolidate"
    SkyTab.Nebula -> "nebula"
    SkyTab.Library -> "library"
}

@Composable
private fun BottomNav(state: SkyState, nav: Dp, onEvent: (SkyEvent) -> Unit) {
    val haptics = LocalHapticFeedback.current
    val immersive = state.tab == SkyTab.Nebula
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (immersive) Color(0xF0070910) else CanvasBg)
            .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = nav + 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavItem("chat", skyText(state.lang, "chat"), state.tab == SkyTab.Chat) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onEvent(SkyEvent.Tab(SkyTab.Chat))
        }
        NavItem("nebula", skyText(state.lang, "nebula"), state.tab == SkyTab.Nebula) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onEvent(SkyEvent.Tab(SkyTab.Nebula))
        }
        NavItem("consolidate", skyText(state.lang, "consolidate"), state.tab == SkyTab.Consolidate) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onEvent(SkyEvent.Tab(SkyTab.Consolidate))
        }
        NavItem("library", skyText(state.lang, "library"), state.tab == SkyTab.Library) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onEvent(SkyEvent.Tab(SkyTab.Library))
        }
    }
}

@Composable
private fun NavItem(icon: String, label: String, on: Boolean, click: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .semantics { contentDescription = "tab-$icon" }
            .clickable(onClick = click)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Box(
            Modifier
                .background(if (on) Accent.copy(alpha = 0.16f) else Color.Transparent, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            SkyIcon(icon, if (on) Accent else Muted, Modifier.size(22.dp))
        }
        Text(label, color = if (on) Accent else Muted, fontSize = 12.sp)
    }
}

@Composable
private fun Drawer(state: SkyState, top: Dp, onEvent: (SkyEvent) -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color(0xCC000000)).clickable { onEvent(SkyEvent.CloseDrawer) })
        Column(
            Modifier
                .fillMaxHeight()
                .width(300.dp)
                .background(Color(0xFF101012))
                .padding(top = top + 20.dp, start = 8.dp, end = 8.dp, bottom = 16.dp)
                .pointerInput(Unit) { detectTapGestures { } },
        ) {
            Text(skyText(state.lang, "conversations"), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 12.dp))
            Spacer(Modifier.height(12.dp))
            if (state.conversations.isEmpty()) {
                Text(skyText(state.lang, "emptyConv"), color = Muted)
            }
            LazyColumn {
                items(state.conversations, key = { it.id }) { conversation ->
                    val title = conversation.title.ifBlank { skyText(state.lang, "newChat") }.let {
                        if (it == "新对话") skyText(state.lang, "newChat") else it
                    }
                    Text(
                        title,
                        color = Ink,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onEvent(SkyEvent.OpenConversation(conversation.id)) }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsPane(state: SkyState, top: Dp, nav: Dp, onEvent: (SkyEvent) -> Unit) {
    var armed by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(CanvasBg).verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = top + 12.dp, bottom = nav + 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(skyText(state.lang, "settings"), style = MaterialTheme.typography.titleLarge)
            SkyIcon("close", Ink, Modifier.size(24.dp).clickable { onEvent(SkyEvent.CloseSettings) })
        }
        if (state.updatePhase.isNotBlank() && state.updatePhase != "latest") {
            SettingGroup(skyText(state.lang, "updateReady")) {
                if (state.updateVersion.isNotBlank()) {
                    Text(
                        "${skyAppName(state.lang)} ${state.updateVersion}",
                        color = Ink,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                    )
                }
                if (state.updateMessage.isNotBlank()) {
                    Text(state.updateMessage, color = Ink, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp))
                }
                if (state.updateNotes.isNotBlank()) {
                    Text(
                        state.updateNotes,
                        color = Muted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        maxLines = 6,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    )
                }
                if (state.updatePhase == "available" || state.updatePhase == "need_permission" || state.updatePhase == "error") {
                    SettingRow(skyText(state.lang, "updateDownload"), onClick = { onEvent(SkyEvent.StartUpdate) })
                }
                SettingRow(skyText(state.lang, "close"), onClick = { onEvent(SkyEvent.DismissUpdate) })
            }
        }
        SettingGroup(skyText(state.lang, "backend")) {
            Row(Modifier.fillMaxWidth().background(SurfaceHi, Pill).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ModeChip(skyText(state.lang, "backendAuto"), state.backendMode == "auto", Modifier.weight(1f)) { onEvent(SkyEvent.BackendMode("auto")) }
                ModeChip(skyText(state.lang, "backendGpu"), state.backendMode == "gpu", Modifier.weight(1f)) { onEvent(SkyEvent.BackendMode("gpu")) }
                ModeChip(skyText(state.lang, "backendCpu"), state.backendMode == "cpu", Modifier.weight(1f)) { onEvent(SkyEvent.BackendMode("cpu")) }
            }
            if (state.backendLine.isNotBlank()) {
                Text(state.backendLine, color = Muted, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp))
            }
            SettingRow(skyText(state.lang, "wifi")) {
                Switch(
                    checked = state.wifiOnly,
                    onCheckedChange = { onEvent(SkyEvent.WifiOnly(it)) },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = Color(0xFFE4E4E6),
                        checkedThumbColor = CanvasBg,
                        uncheckedTrackColor = SurfaceHi,
                        uncheckedThumbColor = Muted,
                        uncheckedBorderColor = Color.Transparent,
                        checkedBorderColor = Color.Transparent,
                    ),
                )
            }
        }
        SettingGroup(skyText(state.lang, "manifest")) {
            OutlinedTextField(
                value = state.manifestUrl,
                onValueChange = { onEvent(SkyEvent.ManifestUrl(it)) },
                placeholder = { Text(skyText(state.lang, "manifest"), color = Muted) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                textStyle = MaterialTheme.typography.bodyMedium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Ink,
                    unfocusedTextColor = Ink,
                    focusedBorderColor = Hair,
                    unfocusedBorderColor = Hair,
                    focusedContainerColor = SurfaceHi,
                    unfocusedContainerColor = SurfaceHi,
                    cursorColor = Ink,
                ),
            )
            SettingRow(skyText(state.lang, "useUrl"), onClick = { onEvent(SkyEvent.ApplyManifest) })
        }
        SettingGroup(skyText(state.lang, "language")) {
            Row(Modifier.fillMaxWidth().background(SurfaceHi, Pill).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ModeChip("中文", state.lang == "zh", Modifier.weight(1f)) { onEvent(SkyEvent.Lang("zh")) }
                ModeChip("EN", state.lang == "en", Modifier.weight(1f)) { onEvent(SkyEvent.Lang("en")) }
            }
        }
        SettingGroup(skyText(state.lang, "about")) {
            SettingRow(skyText(state.lang, "exportDiag"), onClick = { onEvent(SkyEvent.ExportDiagnostics) })
            SettingRow("${skyText(state.lang, "storage")} · ${state.storageLabel}")
            SettingRow(
                if (armed) skyText(state.lang, "clearConfirm") else skyText(state.lang, "clearModels"),
                onClick = { if (armed) onEvent(SkyEvent.ClearModels) else armed = true },
            )
            SettingRow("${skyAppName(state.lang)} ${state.versionName}")
            SettingRow(skyText(state.lang, "checkUpdate"), onClick = { onEvent(SkyEvent.CheckUpdate) })
            if (state.updatePhase == "latest") {
                Text(skyText(state.lang, "updateLatest"), color = Muted, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp))
            }
        }
        SettingGroup(skyText(state.lang, "advanced")) {
            SettingRow(skyText(state.lang, "import"), onClick = { onEvent(SkyEvent.ImportExperts) })
            SettingRow(skyText(state.lang, "selfCheck"), onClick = { onEvent(SkyEvent.SelfCheck) })
            if (state.note.isNotEmpty()) {
                Text(state.note, color = Muted, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp))
            }
        }
    }
}

@Composable
private fun SettingGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp, bottom = 4.dp))
        Column(
            Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) { content() }
    }
}

@Composable
private fun SettingRow(label: String, onClick: (() -> Unit)? = null, trailing: (@Composable () -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Ink, fontSize = 16.sp, modifier = Modifier.weight(1f))
        if (trailing != null) trailing()
    }
}

@Composable
private fun UpdateCard(state: SkyState, onEvent: (SkyEvent) -> Unit, modifier: Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                listOf(skyAppName(state.lang), skyText(state.lang, "updateReady"), state.updateVersion)
                    .filter { it.isNotBlank() }
                    .joinToString(" · "),
                color = Ink,
                fontSize = 16.sp,
                lineHeight = 22.sp,
            )
            SkyIcon("close", Accent, Modifier.size(24.dp).clickable { onEvent(SkyEvent.DismissUpdate) })
        }
        if (state.updateNotes.isNotBlank()) {
            Text(
                state.updateNotes,
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 6,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (state.updateMessage.isNotBlank()) {
            Text(state.updateMessage, color = Ink, fontSize = 14.sp)
        }
        val action = when (state.updatePhase) {
            "need_permission" -> skyText(state.lang, "updatePermission")
            "installing" -> skyText(state.lang, "updateInstalling")
            else -> ""
        }
        if (action.isNotBlank() && state.updateMessage.isBlank()) {
            Text(action, color = Ink, fontSize = 14.sp)
        }
        if (state.updatePhase == "available" || state.updatePhase == "need_permission" || state.updatePhase == "error") {
            Text(
                skyText(state.lang, "updateDownload"),
                color = Ink,
                fontSize = 16.sp,
                modifier = Modifier.clickable { onEvent(SkyEvent.StartUpdate) }.padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun ModeChip(label: String, on: Boolean, modifier: Modifier = Modifier, click: () -> Unit) {
    Text(
        label,
        color = if (on) Ink else Muted,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .background(if (on) CanvasBg else Color.Transparent, Pill)
            .clickable(onClick = click)
            .padding(horizontal = 8.dp, vertical = 8.dp),
    )
}

@Composable
internal fun rememberSerif(): ComposeFontFamily {
    val context = LocalContext.current
    return remember {
        val latin = Font.Builder(context.resources, R.font.eb_garamond).build()
        val cjk = Font.Builder(context.resources, R.font.noto_serif_sc).build()
        val face = Typeface.CustomFallbackBuilder(FontFamily.Builder(latin).build())
            .addCustomFallback(FontFamily.Builder(cjk).build())
            .build()
        ComposeFontFamily(Typeface.create(face, Typeface.NORMAL))
    }
}

@Composable
internal fun rememberSans(): ComposeFontFamily {
    val context = LocalContext.current
    return remember {
        val font = Font.Builder(context.resources, R.font.noto_sans_sc).build()
        val face = Typeface.CustomFallbackBuilder(FontFamily.Builder(font).build()).build()
        ComposeFontFamily(face)
    }
}

@Composable
internal fun SkyIcon(kind: String, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.105f
        when (kind) {
            "menu" -> {
                for (i in 0..2) {
                    val y = h * (0.28f + i * 0.22f)
                    drawLine(tint, Offset(w * 0.18f, y), Offset(w * 0.82f, y), sw, StrokeCap.Round)
                }
            }
            "gear" -> {
                drawCircle(tint, w * 0.16f, style = Stroke(sw))
                drawCircle(tint, w * 0.06f)
                for (i in 0 until 8) {
                    val a = i * (Math.PI / 4).toFloat()
                    drawCircle(tint, w * 0.055f, Offset(w / 2 + cos(a) * w * 0.34f, h / 2 + sin(a) * h * 0.34f))
                }
            }
            "plus" -> {
                drawLine(tint, Offset(w / 2, h * 0.22f), Offset(w / 2, h * 0.78f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.22f, h / 2), Offset(w * 0.78f, h / 2), sw, StrokeCap.Round)
            }
            "send" -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.78f), Offset(w * 0.50f, h * 0.24f), sw * 1.35f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.26f, h * 0.46f), Offset(w * 0.50f, h * 0.20f), sw * 1.35f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.74f, h * 0.46f), Offset(w * 0.50f, h * 0.20f), sw * 1.35f, StrokeCap.Round)
            }
            "down" -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.72f), sw * 1.2f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.28f, h * 0.52f), Offset(w * 0.50f, h * 0.76f), sw * 1.2f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.72f, h * 0.52f), Offset(w * 0.50f, h * 0.76f), sw * 1.2f, StrokeCap.Round)
            }
            "close" -> {
                drawLine(tint, Offset(w * 0.28f, h * 0.28f), Offset(w * 0.72f, h * 0.72f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.72f, h * 0.28f), Offset(w * 0.28f, h * 0.72f), sw, StrokeCap.Round)
            }
            "chat" -> {
                val left = w * 0.10f
                val top = h * 0.16f
                val right = w * 0.90f
                val bottom = h * 0.60f
                val bubble = Path().apply {
                    addRoundRect(
                        RoundRect(left, top, right, bottom, CornerRadius(w * 0.07f, h * 0.07f)),
                    )
                }
                drawPath(bubble, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
                val tail = Path().apply {
                    moveTo(w * 0.26f, bottom - 1f)
                    lineTo(w * 0.18f, h * 0.90f)
                    lineTo(w * 0.48f, bottom - 1f)
                    close()
                }
                drawPath(tail, tint)
                val y1 = top + (bottom - top) * 0.38f
                val y2 = top + (bottom - top) * 0.64f
                drawLine(tint, Offset(left + w * 0.12f, y1), Offset(right - w * 0.12f, y1), sw * 0.65f, StrokeCap.Round)
                drawLine(tint, Offset(left + w * 0.12f, y2), Offset(right - w * 0.30f, y2), sw * 0.65f, StrokeCap.Round)
            }
            "nebula" -> {
                drawCircle(tint, w * 0.18f, Offset(w * 0.38f, h * 0.56f), style = Stroke(sw))
                drawCircle(tint, w * 0.12f, Offset(w * 0.66f, h * 0.40f), style = Stroke(sw))
                drawCircle(tint, w * 0.045f, Offset(w * 0.66f, h * 0.40f))
            }
            "consolidate" -> {
                drawCircle(tint, w * 0.32f, style = Stroke(sw))
                val path = Path().apply {
                    moveTo(w * 0.32f, h * 0.52f)
                    lineTo(w * 0.46f, h * 0.66f)
                    lineTo(w * 0.72f, h * 0.38f)
                }
                drawPath(path, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            "library" -> {
                val left = Path().apply {
                    moveTo(w * 0.50f, h * 0.22f)
                    lineTo(w * 0.16f, h * 0.32f)
                    lineTo(w * 0.16f, h * 0.78f)
                    lineTo(w * 0.50f, h * 0.66f)
                    close()
                }
                val right = Path().apply {
                    moveTo(w * 0.50f, h * 0.22f)
                    lineTo(w * 0.84f, h * 0.32f)
                    lineTo(w * 0.84f, h * 0.78f)
                    lineTo(w * 0.50f, h * 0.66f)
                    close()
                }
                drawPath(left, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(right, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}

@Composable
internal fun MilkyWay(paused: Boolean, rich: Boolean = false) {
    var phase by remember { mutableFloatStateOf(0.4f) }
    LaunchedEffect(paused, rich) {
        if (paused || !rich) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(48)
            phase += 0.004f
        }
    }
    Canvas(Modifier.fillMaxSize()) {
        if (!rich) {
            drawRect(CanvasBg)
            repeat(28) { i ->
                val px = ((i * 137) % 1000) / 1000f * size.width
                val py = ((i * 89 + 40) % 1000) / 1000f * size.height
                drawCircle(Color.White.copy(alpha = 0.045f), size.minDimension * 0.0011f, Offset(px, py))
            }
        } else {
        drawRect(Night)
        drawRect(
            Brush.verticalGradient(
                listOf(Color(0xFF10182C), Night, Color(0xFF0A0C16), Night),
            ),
        )
        drawCircle(
            Brush.radialGradient(
                listOf(Color(0x66402868), Color(0x22182040), Color.Transparent),
                center = Offset(size.width * 0.48f, size.height * 0.40f),
                radius = size.width * 0.85f,
            ),
            radius = size.maxDimension,
            center = Offset(size.width * 0.5f, size.height * 0.42f),
        )
        drawOval(
            Brush.radialGradient(
                listOf(Color(0x66B48A58), Color(0x33402820), Color.Transparent),
                center = Offset(size.width * 0.42f, size.height * 0.36f),
                radius = size.width * 0.72f,
            ),
            topLeft = Offset(-size.width * 0.2f, size.height * 0.12f),
            size = Size(size.width * 1.45f, size.height * 0.38f),
        )
        drawOval(
            Brush.radialGradient(
                listOf(Color(0x557EF0E0), Color(0x22184858), Color.Transparent),
                center = Offset(size.width * 0.70f, size.height * 0.46f),
                radius = size.width * 0.42f,
            ),
            topLeft = Offset(size.width * 0.32f, size.height * 0.30f),
            size = Size(size.width * 0.72f, size.height * 0.28f),
        )
        drawOval(
            Brush.radialGradient(
                listOf(Color(0x44E07068), Color(0x22181020), Color.Transparent),
                center = Offset(size.width * 0.28f, size.height * 0.50f),
                radius = size.width * 0.36f,
            ),
            topLeft = Offset(-size.width * 0.05f, size.height * 0.34f),
            size = Size(size.width * 0.55f, size.height * 0.26f),
        )
        drawCircle(
            Brush.radialGradient(
                listOf(Color(0x44F2D291), Color.Transparent),
                center = Offset(size.width * 0.52f, size.height * 0.38f),
                radius = size.width * 0.22f,
            ),
            radius = size.width * 0.28f,
            center = Offset(size.width * 0.52f, size.height * 0.38f),
        )
        val layers = intArrayOf(90, 160, 240)
        for (layer in layers.indices) {
            val count = layers[layer]
            val radius = if (layer == 0) size.minDimension * 0.0032f else if (layer == 1) size.minDimension * 0.0018f else size.minDimension * 0.001f
            for (i in 0 until count) {
                val px = ((i * 97 + layer * 53) % 1000) / 1000f * size.width
                val py = ((i * 57 + layer * 91) % 1000) / 1000f * size.height
                val nx = (px / size.width) - 0.5f
                val ny = (py / size.height) - 0.5f
                val rot = -0.42f
                val band = nx * sin(rot) + ny * cos(rot)
                val density = exp(-(band * band) / 0.045f)
                val tw = (0.16f + 0.7f * density) * (0.55f + 0.45f * ((sin(phase * 2f + i + layer) + 1f) / 2f))
                val warm = (i + layer) % 7 == 0
                val cool = (i + layer) % 11 == 0
                val tint = when {
                    warm -> Gold
                    cool -> Accent2
                    else -> Color.White
                }
                val center = Offset(px, py)
                if (density > 0.55f || layer == 0 && i % 4 == 0) {
                    drawCircle(tint.copy(alpha = (tw * 0.28f).coerceIn(0.04f, 0.35f)), radius * 5.5f, center)
                }
                drawCircle(tint.copy(alpha = tw.coerceIn(0.08f, 0.95f)), radius + if (density > 0.7f) radius else 0f, center)
            }
        }
        val heroes = arrayOf(
            0.16f to 0.18f,
            0.78f to 0.14f,
            0.86f to 0.62f,
            0.22f to 0.72f,
            0.58f to 0.84f,
            0.48f to 0.30f,
        )
        heroes.forEachIndexed { index, (fx, fy) ->
            val center = Offset(size.width * fx, size.height * fy)
            val glow = if (index % 2 == 0) Gold else Color(0xFFD7E6FF)
            val halo = size.minDimension * 0.02f
            drawCircle(glow.copy(alpha = 0.20f), halo, center)
            drawCircle(Color.White.copy(alpha = 0.95f), halo * 0.12f, center)
            val arm = halo * 0.85f
            drawLine(glow.copy(alpha = 0.55f), center - Offset(arm, 0f), center + Offset(arm, 0f), halo * 0.06f)
            drawLine(glow.copy(alpha = 0.40f), center - Offset(0f, arm), center + Offset(0f, arm), halo * 0.05f)
        }
        }
    }
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
private fun ChatPane(state: SkyState, ime: Dp, onEvent: (SkyEvent) -> Unit) {
    val readyToSend = state.sendAvailable && state.draft.isNotBlank()
    val send = { onEvent(SkyEvent.Send(state.conversationId)) }
    val shown = state.messages + if (state.generating) {
        listOf(SkyMessage("assistant", state.streaming))
    } else {
        emptyList()
    }
    val listState = rememberLazyListState()
    val ordered = shown.asReversed()
    var stick by remember { mutableStateOf(true) }
    val away by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 72
        }
    }
    LaunchedEffect(listState.isScrollInProgress, away) {
        if (listState.isScrollInProgress) stick = !away
    }
    LaunchedEffect(shown.size) {
        if (stick && ordered.isNotEmpty()) listState.scrollToItem(0)
    }
    LaunchedEffect(state.streaming) {
        if (!stick || state.streaming.isEmpty() || ordered.isEmpty()) return@LaunchedEffect
        if (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 24) return@LaunchedEffect
        listState.scrollToItem(0)
    }
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (!copied) return@LaunchedEffect
        kotlinx.coroutines.delay(1400)
        copied = false
    }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().imePadding()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(Modifier.fillMaxSize(), state = listState, reverseLayout = true) {
                items(ordered.size) { index ->
                    val live = state.generating && index == 0
                    Bubble(
                        state.lang,
                        ordered[index],
                        live,
                        if (live) state.waitSeconds else 0,
                        state.liveMotion,
                        onCopied = { copied = true },
                        onSource = { onEvent(SkyEvent.OpenPassage(it)) },
                        onCorrection = { id, confirm -> onEvent(SkyEvent.ResolveCorrection(id, confirm)) },
                    )
                }
            }
            if (away && shown.isNotEmpty()) {
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 8.dp)
                        .size(36.dp)
                        .background(SurfaceHi, CircleShape)
                        .semantics { contentDescription = "scrollBottom" }
                        .clickable {
                            stick = true
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch { listState.scrollToItem(0) }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    SkyIcon("down", Ink, Modifier.size(16.dp))
                }
            }
            if (shown.isEmpty()) {
                Column(
                    Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(skyText(state.lang, "greet"), color = Ink, fontSize = 22.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    listOf("suggest1", "suggest2", "suggest3", "suggest4").forEach { key ->
                        val label = skyText(state.lang, key)
                        Text(
                            label,
                            color = Ink,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .background(Surface, Pill)
                                .clickable { onEvent(SkyEvent.Draft(label, state.conversationId)) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
        if (docJobActive(state.docJob)) {
            DocProgress(state, onEvent)
        }
        if (state.toast.isNotBlank()) {
            Text(
                state.toast,
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .background(Surface, CardShape)
                    .clickable { onEvent(SkyEvent.DismissToast) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
        // 语义放在输入框外面。交给 OutlinedTextField 的 modifier 会被装饰层盖住，
        // 无障碍树里只剩一个没有 EditableText 的 View，真输入法和 UiAutomator 都打不进去。
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .padding(end = 8.dp, bottom = 8.dp)
                .size(44.dp)
                .background(Surface, CircleShape)
                .semantics { contentDescription = "importDocument" }
                .clickable { onEvent(SkyEvent.ImportDocument) },
            contentAlignment = Alignment.Center,
        ) {
            SkyIcon("plus", Ink, Modifier.size(18.dp))
        }
        Box(
            Modifier.weight(1f).semantics {
                testTagsAsResourceId = true
                testTag = "composer"
                contentDescription = "composer"
                editableText = AnnotatedString(state.draft)
                setText { updated ->
                    onEvent(SkyEvent.Draft(updated.text, state.conversationId))
                    true
                }
            },
        ) {
            OutlinedTextField(
                value = state.draft,
                onValueChange = { onEvent(SkyEvent.Draft(it, state.conversationId)) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(bottom = 8.dp),
                placeholder = { Text(skyText(state.lang, "placeholder"), color = Muted) },
                textStyle = MaterialTheme.typography.bodyLarge,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Ink,
                    unfocusedTextColor = Ink,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent,
                    focusedContainerColor = Surface,
                    unfocusedContainerColor = Surface,
                    cursorColor = Ink,
                    focusedPlaceholderColor = Muted,
                    unfocusedPlaceholderColor = Muted,
                ),
                keyboardOptions = KeyboardOptions(imeAction = if (state.sendAvailable) ImeAction.Send else ImeAction.None),
                keyboardActions = KeyboardActions(onSend = { if (readyToSend) send() }),
                trailingIcon = {
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.material3.LocalMinimumInteractiveComponentSize provides 0.dp,
                    ) {
                        Box(
                            Modifier
                                .padding(end = 6.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (readyToSend) Accent else SurfaceHi)
                                .semantics { contentDescription = "send" }
                                .clickable(enabled = readyToSend) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    send()
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            SkyIcon("send", if (readyToSend) CanvasBg else Muted, Modifier.size(16.dp))
                        }
                    }
                },
                maxLines = 4,
            )
        }
        }
        if (copied) {
            Text(
                skyText(state.lang, "copied"),
                color = Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        if (state.imeBottom > 0.dp) FakeKeyboard(state.imeBottom)
    }
}

@Composable
private fun Bubble(
    lang: String,
    message: SkyMessage,
    streaming: Boolean,
    waitSeconds: Int,
    liveMotion: Boolean,
    onCopied: () -> Unit = {},
    onSource: (DocChip) -> Unit = {},
    onCorrection: (String, Boolean) -> Unit = { _, _ -> },
) {
    val user = message.role == "user"
    val typing = streaming && message.text.isBlank()
    val serif = rememberSerif()
    val clipboard = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current
    val body = TextStyle(
        fontFamily = serif,
        fontSize = 17.sp,
        lineHeight = 27.sp,
        color = Ink,
        lineBreak = CjkBreak,
        hyphens = Hyphens.None,
    )
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .pointerInput(message.text) {
                if (message.text.isBlank()) return@pointerInput
                detectTapGestures(onLongPress = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    clipboard.setText(AnnotatedString(message.text))
                    onCopied()
                })
            },
        horizontalArrangement = if (user) Arrangement.End else Arrangement.Start,
    ) {
        Column(if (user) Modifier.widthIn(max = 300.dp) else Modifier.fillMaxWidth()) {
            if (typing) {
                TypingDots(liveMotion)
                if (waitSeconds >= 3) {
                    Text(
                        if (lang == "en") "Waited ${waitSeconds}s" else "已等待 ${waitSeconds} 秒",
                        color = Muted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            } else if (user) {
                Text(
                    message.text,
                    color = Ink,
                    style = MaterialTheme.typography.bodyLarge.copy(lineBreak = CjkBreak, hyphens = Hyphens.None),
                    modifier = Modifier
                        .background(SurfaceHi, BubbleShape)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                )
            } else {
                Text(
                    message.text,
                    color = Ink,
                    style = body,
                    modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                )
            }
            if (!user && !streaming && !typing) {
                if (message.correction != null) {
                    CorrectionCard(lang, message.correction, onCorrection)
                } else if (message.sources.isNotEmpty()) {
                    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        message.sources.forEach { chip ->
                            Text(
                                chip.label,
                                color = Accent,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .background(Accent.copy(alpha = 0.12f), Pill)
                                    .semantics { contentDescription = "docSource" }
                                    .clickable { onSource(chip) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                } else if (message.noticed) {
                    Text(skyText(lang, "noticed"), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                } else if (!message.expert.isNullOrBlank()) {
                    Text(
                        skyText(lang, "memoryUsed"),
                        color = Accent,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .background(Accent.copy(alpha = 0.12f), Pill)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                } else {
                    Text(skyText(lang, "memoryNone"), color = Muted.copy(alpha = 0.7f), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun CorrectionCard(lang: String, card: ChatCorrection, resolve: (String, Boolean) -> Unit) {
    val en = lang == "en"
    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp)
            .background(SurfaceHi, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(EntityGround.assistantVoice(card.fact.statement, card.fact.entity), color = Ink)
        when (card.status) {
            CorrectionStatus.Pending -> {
                TextButton(onClick = { resolve(card.id, true) }) {
                    Text(if (en) "Confirm update" else "确认更新", color = Accent)
                }
                TextButton(onClick = { resolve(card.id, false) }) {
                    Text(if (en) "Don't update" else "不更新", color = Ink)
                }
            }
            else -> Text(
                when (card.status) {
                    CorrectionStatus.Confirmed -> if (en) "Memory updated" else "记忆已更新"
                    CorrectionStatus.Superseded -> if (en) "Replaced by a newer correction" else "已被更新的纠正替代"
                    else -> if (en) "Not updated" else "未更新"
                },
                color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
private fun TypingDots(live: Boolean) {
    var phase by remember { mutableIntStateOf(0) }
    LaunchedEffect(live) {
        if (!live) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(280)
            phase = (phase + 1) % 3
        }
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clearAndSetSemantics {
                testTagsAsResourceId = true
                testTag = "typing"
                contentDescription = "typing-$phase"
            }
            .padding(horizontal = 2.dp, vertical = 8.dp),
    ) {
        repeat(3) { index ->
            val on = !live || index == phase
            Box(
                Modifier
                    .size(7.dp)
                    .background(if (on) Ink else Muted.copy(alpha = 0.28f), CircleShape),
            )
        }
    }
}

@Composable
private fun FakeKeyboard(height: Dp) {
    Column(
        Modifier.fillMaxWidth().height(height).padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(3) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(8) {
                    Box(Modifier.weight(1f).height(28.dp).background(SurfaceHi, RoundedCornerShape(6.dp)))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.weight(1f).height(28.dp).background(SurfaceHi, RoundedCornerShape(6.dp)))
            Box(Modifier.width(72.dp).height(28.dp).background(Ink, RoundedCornerShape(6.dp)))
        }
    }
}

internal val stageIds = listOf("extract", "gate", "build", "train", "recall", "register")

internal fun stageStates(stage: String): List<String> {
    if (stage == "done") return stageIds.map { "done" }
    val at = stageIds.indexOf(stage)
    if (at < 0) return stageIds.map { "pending" }
    return stageIds.mapIndexed { index, _ ->
        when {
            index < at -> "done"
            index == at -> "active"
            else -> "pending"
        }
    }
}

private fun shownTrain(state: SkyState): TrainSnapshot {
    if (state.train.state.isNotBlank() || state.train.step > 0 || state.train.logTail.isNotBlank()) return state.train
    if (!state.training && state.loss.isEmpty()) return TrainSnapshot()
    return TrainSnapshot(
        state = if (state.training) "running" else "done",
        stage = if (state.training) "train" else "done",
        step = state.loss.size,
        total = state.loss.size,
        epoch = if (state.loss.isEmpty()) 0 else 1,
        epochs = if (state.loss.isEmpty()) 0 else 1,
        loss = state.loss.lastOrNull(),
    )
}

private fun batchRunningNow(state: SkyState, snap: TrainSnapshot): Boolean {
    if (state.training || snap.state == "running") return true
    return state.batchItems.any { it.status == "running" || it.status == "queued" }
}

private fun batchWaitingNow(state: SkyState, snap: TrainSnapshot): Boolean {
    if (batchRunningNow(state, snap)) return false
    return snap.state == "waiting" || state.batchItems.any { it.status == "waiting" }
}

@Composable
private fun PendingQueue(state: SkyState, rows: List<SkyBatchItem>, onEvent: (SkyEvent) -> Unit) {
    val snap = shownTrain(state)
    val busy = batchRunningNow(state, snap) || batchWaitingNow(state, snap)
    Column(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp).semantics { contentDescription = "pendingQueue" }) {
        val openRows = rows.filter { it.status != "done" }
        val doneRows = rows.filter { it.status == "done" }
        if (openRows.isNotEmpty()) {
            Text(
                "${skyText(state.lang, "pendingHead")} · ${openRows.size}",
                color = Muted,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            openRows.forEachIndexed { index, row -> QueueCard(state, row, index, busy, onEvent) }
        }
        if (doneRows.isNotEmpty()) {
            Text(
                "${skyText(state.lang, "batchDone")} · ${doneRows.size}",
                color = Muted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = if (openRows.isEmpty()) 0.dp else 8.dp, bottom = 8.dp),
            )
            doneRows.forEachIndexed { index, row -> QueueCard(state, row, index, busy, onEvent) }
        }
    }
}

@Composable
private fun QueueCard(state: SkyState, row: SkyBatchItem, index: Int, busy: Boolean, onEvent: (SkyEvent) -> Unit) {
    val canTrain = !busy && row.status.isBlank()
    key(row.statement + row.status) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .background(Surface, CardShape)
                .clickable(enabled = canTrain) { onEvent(SkyEvent.TrainPending(row.statement)) }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .semantics { contentDescription = "pending-$index" },
        ) {
            Text(
                row.statement,
                color = Ink,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                style = TextStyle(lineBreak = CjkBreak, hyphens = Hyphens.None, fontSize = 15.sp, lineHeight = 22.sp, color = Ink),
            )
            val merged = mergedCaption(state.lang, row.merged)
            if (merged.isNotEmpty()) {
                Text(merged, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            }
            if (row.status.isNotBlank()) {
                Text(batchStatusText(state.lang, row.status), color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

private fun batchStatusText(lang: String, status: String): String {
    val key = when (status) {
        "queued" -> "batchQueued"
        "running" -> "batchRunning"
        "done" -> "batchDone"
        "error" -> "batchFailed"
        "waiting" -> "batchWaiting"
        else -> status
    }
    return skyText(lang, key)
}

@Composable
private fun ConsolidatePane(state: SkyState, onEvent: (SkyEvent) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        StageTimeline(state)
        val snap = shownTrain(state)
        val chartLoss = lossChartValues(snap, state.loss)
        val runningNow = batchRunningNow(state, snap)
        val waitingNow = batchWaitingNow(state, snap)
        val shownPending = collapseShownPending(state.pendingDrafts)
        val shownBatch = collapseShownBatch(state.batchItems)
        val openRows = openConsolidateRows(
            shownPending.map { it.statement },
            shownBatch.map { it.statement to it.status },
        )
        val queueRows = openRows.map { (line, status) ->
            val merged = shownPending.firstOrNull { it.statement == line }?.merged ?: 1
            SkyBatchItem(line, status, merged)
        }
        val trainable = queueRows.count { it.status.isBlank() }
        val showTrainAll = !runningNow && !waitingNow && trainable >= 2 && snap.state != "error"
        val showRun = chartLoss.isNotEmpty() || state.training || snap.step > 0 || snap.state == "error"
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (showRun) {
                if (snap.state == "running" || snap.state == "waiting") {
                    Spacer(Modifier.height(16.dp))
                    TrainBars(snap)
                }
                val progress = formatTrainProgress(state.lang, snap)
                if (progress.isNotBlank()) {
                    Text(
                        progress,
                        color = if (snap.state == "error") Ink else Muted,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        style = TextStyle(
                            color = if (snap.state == "error") Ink else Muted,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            lineBreak = CjkBreak,
                            hyphens = Hyphens.None,
                        ),
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .background(if (snap.state == "error") Surface else Color.Transparent, CardShape)
                            .padding(horizontal = if (snap.state == "error") 14.dp else 0.dp, vertical = if (snap.state == "error") 12.dp else 0.dp)
                            .semantics { contentDescription = "trainProgress" },
                    )
                }
                if (chartLoss.isNotEmpty() || (state.training && snap.step > 0)) {
                    Spacer(Modifier.height(8.dp))
                    LossChart(chartLoss, state.lang)
                }
                Spacer(Modifier.height(8.dp))
            }
            val multi = queueRows.size >= 2 || (queueRows.size == 1 && state.statement.isBlank() && state.entity.isBlank())
            if (multi) {
                PendingQueue(state, queueRows, onEvent)
            } else if (state.statement.isBlank() && state.entity.isBlank()) {
                Text(
                    skyText(state.lang, "stage.pending"),
                    color = Muted,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(vertical = 18.dp),
                )
            } else {
                FactCard(state, onEvent, showActions = !runningNow && !waitingNow && snap.state != "error")
            }
            val progressShown = if (showRun) formatTrainProgress(state.lang, snap) else ""
            if (state.status.isNotEmpty() && snap.state != "error") {
                val stageWord = skyText(state.lang, "stage.${snap.stage.ifBlank { "train" }}")
                val doneWord = skyText(state.lang, "batchDone")
                val redundant = state.status == stageWord || state.status == doneWord || (progressShown.isNotBlank() && progressShown.startsWith(state.status))
                if (!redundant) {
                    Text(
                        state.status,
                        color = Ink,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        if (showTrainAll) {
            Text(
                "${skyText(state.lang, "trainAll")} (${trainable})",
                color = CanvasBg,
                fontSize = 15.sp,
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 8.dp)
                    .background(Ink, Pill)
                    .clickable { onEvent(SkyEvent.TrainAll) }
                    .semantics { contentDescription = "trainAll" }
                    .padding(vertical = 10.dp, horizontal = 14.dp),
            )
        } else if (waitingNow) {
            Text(
                skyText(state.lang, "trainNow"),
                color = CanvasBg,
                fontSize = 15.sp,
                modifier = Modifier
                    .padding(top = 6.dp, bottom = 8.dp)
                    .background(Ink, Pill)
                    .clickable { onEvent(SkyEvent.TrainAll) }
                    .semantics { contentDescription = "trainNow" }
                    .padding(vertical = 10.dp, horizontal = 14.dp),
            )
        } else if (runningNow || confirmTrainShown(state.training, snap.state, state.batchItems.map { it.status })) {
            TrainActionRow(state, onEvent, showConfirm = !runningNow)
        }
    }
}

@Composable
private fun TrainActionRow(state: SkyState, onEvent: (SkyEvent) -> Unit, showConfirm: Boolean) {
    val haptics = LocalHapticFeedback.current
    Row(
        Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (showConfirm) {
            Text(
                skyText(state.lang, if (state.train.state == "error") "retry" else "train"),
                color = CanvasBg,
                fontSize = 15.sp,
                modifier = Modifier
                    .background(Ink, Pill)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onEvent(SkyEvent.Train)
                    }
                    .semantics { contentDescription = if (state.train.state == "error") "retryTrain" else "confirmTrain" }
                    .padding(vertical = 10.dp, horizontal = 14.dp),
            )
        }
        Text(
            skyText(state.lang, if (state.train.state == "error") "giveUp" else "cancel"),
            color = Ink,
            fontSize = 15.sp,
            modifier = Modifier
                .border(1.dp, GlassLine, Pill)
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onEvent(SkyEvent.CancelTrain)
                }
                .semantics { contentDescription = "cancelTrain" }
                .padding(vertical = 10.dp, horizontal = 14.dp),
        )
    }
}

@Composable
private fun TrainBars(snap: TrainSnapshot) {
    // One meter. Step and epoch used to be two gold bars; at 2/8 and 1/4 both were a quarter full.
    Meter(trainFraction(snap))
}

@Composable
private fun Meter(fraction: Float) {
    Box(Modifier.fillMaxWidth().height(3.dp).background(Hair, Pill)) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(3.dp)
                .background(Accent, Pill),
        )
    }
}

@Composable
private fun StageTimeline(state: SkyState) {
    val stage = when {
        state.training || state.train.state == "running" -> state.train.stage.ifBlank { "train" }
        state.train.state == "error" -> state.train.stage.ifBlank { "train" }
        state.train.state == "done" -> "done"
        state.batchItems.isNotEmpty() && state.batchItems.all { it.status == "done" } -> "done"
        state.train.state == "waiting" || state.batchItems.any { it.status == "waiting" } -> ""
        state.batchItems.any { it.status == "running" || it.status == "queued" } -> state.train.stage.ifBlank { "extract" }
        state.entity.isNotBlank() || state.statement.isNotBlank() -> "gate"
        else -> ""
    }
    val states = stageStates(stage)
    var pulse by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(state.liveMotion) {
        if (!state.liveMotion) {
            pulse = 1f
            return@LaunchedEffect
        }
        var dir = 1f
        while (true) {
            kotlinx.coroutines.delay(48)
            pulse += dir * 0.05f
            if (pulse > 1.35f) dir = -1f
            if (pulse < 0.85f) dir = 1f
        }
    }
    Column(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        Canvas(Modifier.fillMaxWidth().height(28.dp)) {
            val step = size.width / stageIds.size
            val y = 14.dp.toPx()
            for (index in 1 until stageIds.size) {
                val lit = states[index] != "pending" || states[index - 1] == "done"
                drawLine(
                    if (lit) Ink.copy(alpha = 0.45f) else Hair,
                    Offset(step * (index - 0.5f), y),
                    Offset(step * (index + 0.5f), y),
                    if (lit) 2.4f else 1.4f,
                )
            }
            stageIds.indices.forEach { index ->
                val mark = states[index]
                val on = mark != "pending"
                val radius = (if (mark == "active") 7f else if (on) 5.2f else 3.6f) * if (mark == "active") pulse else 1f
                val fill = if (mark == "active") Ink else if (on) Muted else Hair
                val center = Offset(step * (index + 0.5f), y)
                drawCircle(fill.copy(alpha = if (on) 0.22f else 0.08f), radius + 9f, center)
                drawCircle(fill, radius, center)
            }
        }
        val focus = stageIds.indices.firstOrNull { states[it] == "active" }
        val caption = when {
            focus != null -> skyText(state.lang, "stage.${stageIds[focus]}")
            states.isNotEmpty() && states.all { it == "done" } -> if (state.lang == "en") "Done" else "完成"
            else -> ""
        }
        if (caption.isNotBlank()) {
            Text(
                caption,
                color = Ink,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun FactCard(state: SkyState, onEvent: (SkyEvent) -> Unit, showActions: Boolean, embedded: Boolean = false) {
    val frame = if (embedded) {
        Modifier.fillMaxWidth().padding(top = 12.dp)
    } else {
        Modifier.fillMaxWidth().padding(top = 8.dp)
            .height(IntrinsicSize.Min)
            .background(Surface, RoundedCornerShape(16.dp))
            .border(1.dp, Color(0x2EC6D6EE), RoundedCornerShape(16.dp))
    }
    Column(frame) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(Modifier.width(2.dp).fillMaxHeight().background(Hair))
            Column(Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(skyText(state.lang, "factWrite"), color = Muted, fontSize = 13.sp)
                BasicTextField(
                    value = state.statement,
                    onValueChange = { onEvent(SkyEvent.Field("statement", it)) },
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, lineHeight = 26.sp, letterSpacing = 0.2.sp),
                    modifier = Modifier.fillMaxWidth(),
                )
                FactLine(skyText(state.lang, "entity"), state.entity) { onEvent(SkyEvent.Field("entity", it)) }
                FactLine(skyText(state.lang, "value"), state.value) { onEvent(SkyEvent.Field("value", it)) }
                FactLine(skyText(state.lang, "question"), state.question) { onEvent(SkyEvent.Field("question", it)) }
                FactLine(skyText(state.lang, "answer"), state.answer) { onEvent(SkyEvent.Field("answer", it)) }
                if (showActions) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            skyText(state.lang, "train"),
                            color = CanvasBg,
                            fontSize = 15.sp,
                            modifier = Modifier
                                .background(Ink, Pill)
                                .clickable { onEvent(SkyEvent.Train) }
                                .semantics { contentDescription = "confirmTrain" }
                                .padding(vertical = 8.dp, horizontal = 14.dp),
                        )
                        Text(
                            skyText(state.lang, "cancel"),
                            color = Ink,
                            fontSize = 15.sp,
                            modifier = Modifier
                                .border(1.dp, GlassLine, Pill)
                                .clickable { onEvent(SkyEvent.CancelTrain) }
                                .semantics { contentDescription = "cancelTrain" }
                                .padding(vertical = 8.dp, horizontal = 14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FactLine(label: String, value: String, onChange: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 2.dp)) {
        Text(label, color = Muted, fontSize = 12.sp, letterSpacing = 0.3.sp)
        BasicTextField(
            value = value,
            onValueChange = onChange,
            textStyle = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 6.dp),
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(GlassLine))
    }
}

@Composable
private fun LossChart(loss: List<Float>, lang: String) {
    val latest = loss.lastOrNull()
    val caption = when {
        latest == null && lang == "en" -> "Loss not in yet"
        latest == null -> "损失还没出来"
        lang == "en" -> "Loss ${"%.2f".format(latest)}"
        else -> "损失 ${"%.2f".format(latest)}"
    }
    Column(
        Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(16.dp))
            .border(1.dp, Hair, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(caption, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(bottom = 4.dp))
        Canvas(Modifier.fillMaxWidth().height(112.dp)) {
            val left = 8f
            val right = size.width - 8f
            val top = 10f
            val bottom = size.height - 8f
            drawLine(Color(0x33B4C6DC), Offset(left, bottom), Offset(right, bottom), 1.2f)
            if (loss.isEmpty()) return@Canvas
            val maxL = (loss.maxOrNull() ?: 0.05f).coerceAtLeast(0.05f)
            fun yOf(value: Float): Float {
                val span = (bottom - top).coerceAtLeast(1f)
                return bottom - (value / maxL).coerceIn(0f, 1f) * span
            }
            fun xOf(index: Int): Float {
                if (loss.size == 1) return (left + right) / 2f
                return left + index / (loss.size - 1f) * (right - left)
            }
            if (loss.size >= 2) {
                val path = Path()
                loss.forEachIndexed { index, value ->
                    val x = xOf(index)
                    val y = yOf(value)
                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, Ink, style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            loss.forEachIndexed { index, value ->
                drawCircle(Ink, if (index == loss.lastIndex) 4.5f else 3f, Offset(xOf(index), yOf(value)))
            }
        }
    }
}

@Composable
private fun NebulaFallback(state: SkyState) {
    if (state.experts.isEmpty()) {
        Text(skyText(state.lang, "emptyNebula"), color = Muted, fontSize = 15.sp, lineHeight = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 48.dp))
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val boardW = maxWidth
        val boardH = maxHeight
        Canvas(Modifier.fillMaxSize()) {
            state.experts.forEachIndexed { index, expert ->
                val cx = size.width * (0.28f + (index % 2) * 0.44f)
                val cy = size.height * (0.30f + (index / 2) * 0.36f)
                val hot = expert.name == state.highlightExpert
                drawCircle(if (hot) Accent2.copy(alpha = 0.22f) else Accent.copy(alpha = 0.10f), 110f, Offset(cx, cy))
                drawCircle(if (hot) Gold.copy(alpha = 0.16f) else Color(0x22C4A060), 58f, Offset(cx, cy))
                expert.facts.forEachIndexed { factIndex, _ ->
                    val ang = factIndex * 0.9f + index
                    val r = 42f + (factIndex % 5) * 16f
                    val at = Offset(cx + cos(ang) * r, cy + sin(ang) * r * 0.72f)
                    drawCircle(Gold.copy(alpha = 0.25f), if (hot) 8f else 5f, at)
                    drawCircle(if (hot) Gold else Gold.copy(alpha = 0.8f), if (hot) 2.6f else 1.8f, at)
                }
            }
        }
        if (state.recallBanner.isNotBlank()) {
            Text(
                state.recallBanner,
                color = Gold,
                fontSize = 14.sp,
                letterSpacing = 0.3.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .background(Color(0xE6070910), RoundedCornerShape(12.dp))
                    .border(1.dp, GlassLine, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
        state.experts.forEachIndexed { index, expert ->
            val hot = expert.name == state.highlightExpert
            val xFrac = 0.28f + (index % 2) * 0.44f
            val yFrac = 0.30f + (index / 2) * 0.36f
            Text(
                expert.label.ifBlank { skyText(state.lang, "library") },
                color = if (hot) Gold else Ink,
                fontSize = 15.sp,
                letterSpacing = 0.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .offset(x = boardW * xFrac - 78.dp, y = boardH * yFrac + 36.dp)
                    .widthIn(max = 168.dp)
                    .background(Color(0xE6070910), RoundedCornerShape(12.dp))
                    .border(1.dp, if (hot) Gold.copy(alpha = 0.45f) else GlassLine, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun LibraryPane(state: SkyState, onEvent: (SkyEvent) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        if (state.pendingFacts.isNotEmpty()) {
            Text(
                skyText(state.lang, "pendingHead"),
                color = Muted,
                fontSize = 13.sp,
                modifier = Modifier.semantics { contentDescription = "pendingFacts" }.padding(bottom = 8.dp),
            )
            state.pendingFacts.forEach { line ->
                Text(
                    line,
                    color = Ink,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .background(Surface, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
        }
        if (state.rememberedFacts.isNotEmpty()) {
            Text(
                skyText(state.lang, "rememberedHead"),
                color = Muted,
                fontSize = 13.sp,
                modifier = Modifier.semantics { contentDescription = "rememberedFacts" }.padding(bottom = 8.dp),
            )
            state.rememberedFacts.forEach { line ->
                Text(
                    line,
                    color = Ink,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .background(Surface, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (state.correctedFacts.isNotEmpty()) {
                item(key = "corrected-memories") {
                    Text(
                        if (state.lang == "en") "Confirmed corrections" else "已更正的记忆",
                        color = Muted, fontSize = 13.sp,
                    )
                }
                items(state.correctedFacts) { line ->
                    Text(
                        line, color = Ink, fontSize = 15.sp, lineHeight = 22.sp,
                        modifier = Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
                item(key = "trained-snapshots") {
                    Text(
                        if (state.lang == "en") "Trained experts · deleting an expert keeps confirmed corrections"
                        else "已训练专家 · 删除专家不影响已确认的更正",
                        color = Muted, fontSize = 13.sp,
                    )
                }
            }
            items(state.libraryExperts ?: state.experts, key = { it.name }) { expert ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Surface, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(expert.label.ifBlank { skyText(state.lang, "library") }, color = Ink, fontSize = 16.sp)
                        if (expert.facts.isNotEmpty()) {
                            Text(
                            keepCjkUnits(expert.facts.take(2).joinToString(" · ")),
                            color = Muted,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            style = TextStyle(color = Muted, fontSize = 13.sp, lineHeight = 18.sp, lineBreak = CjkBreak, hyphens = Hyphens.None),
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        }
                    }
                    Text(
                        skyText(state.lang, "delete"),
                        color = Muted,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clickable { onEvent(SkyEvent.DeleteExpert(expert.name)) },
                    )
                }
            }
            item(key = "documents") {
                Column(Modifier.padding(top = 6.dp)) {
                    Text(
                        skyText(state.lang, "docs"),
                        color = Muted,
                        fontSize = 13.sp,
                        modifier = Modifier.semantics { contentDescription = "documents" }.padding(bottom = 8.dp),
                    )
                    Text(
                        skyText(state.lang, "importDoc"),
                        color = Ink,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .background(Surface, Pill)
                            .semantics { contentDescription = "importDocument" }
                            .clickable { onEvent(SkyEvent.ImportDocument) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                    if (docJobActive(state.docJob) || state.docJob.phase == "error") {
                        DocProgress(state, onEvent)
                        Spacer(Modifier.height(8.dp))
                    }
                    if (state.docs.isEmpty() && !docJobActive(state.docJob)) {
                        Text(
                            skyText(state.lang, "docEmpty"),
                            color = Muted,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    state.docs.forEach { doc ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .background(Surface, RoundedCornerShape(14.dp))
                                .clickable { onEvent(SkyEvent.OpenDoc(doc.id)) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(doc.title, color = Ink, fontSize = 16.sp)
                                Text(
                                    docStat(state.lang, doc),
                                    color = Muted,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            Text(
                                skyText(state.lang, "delete"),
                                color = Muted,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .semantics { contentDescription = "deleteDoc" }
                                    .clickable { onEvent(SkyEvent.DeleteDoc(doc.id)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DocSteps(lang: String, phase: String, percent: Int) {
    val phases = listOf("parse", "split", "index", "points")
    val current = phases.indexOf(phase)
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        phases.forEachIndexed { index, key ->
            if (index > 0) {
                Text(" · ", color = Muted, fontSize = 13.sp)
            }
            val on = index == current
            Text(
                docPhaseLabel(key, lang),
                color = if (on) Accent else Muted,
                fontSize = if (on) 14.sp else 13.sp,
            )
        }
    }
    Text(
        "$percent%",
        color = Accent,
        fontSize = 12.sp,
        modifier = Modifier.padding(top = 4.dp),
    )
}

private fun docJobActive(job: DocJob): Boolean {
    return job.phase in setOf("parse", "split", "index", "points")
}

private fun docStat(lang: String, doc: DocRecord): String {
    return if (lang == "en") {
        "${doc.pages} pages · ${doc.chunks} passages · ${doc.consolidated} consolidated"
    } else {
        "${doc.pages} 页 · ${doc.chunks} 段 · 已巩固 ${doc.consolidated}"
    }
}

@Composable
private fun DocProgress(state: SkyState, onEvent: (SkyEvent) -> Unit) {
    val job = state.docJob
    val label = if (job.phase == "error") {
        if (job.message == PDF_NO_TEXT) pdfNoText(state.lang) else job.message.ifBlank { docPhaseLabel(job.phase, state.lang) }
    } else {
        "${docPhaseLabel(job.phase, state.lang)} ${job.percent}%"
    }
    Column(
        Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(14.dp))
            .semantics { contentDescription = "docProgress" }
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(job.title, color = Ink, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (docJobActive(job)) {
            DocSteps(state.lang, job.phase, job.percent)
        } else {
            Text(label, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
        }
        if (docJobActive(job)) {
            Box(
                Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Hair, Pill),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(job.percent.coerceIn(0, 100) / 100f)
                        .height(3.dp)
                        .background(Accent, Pill),
                )
            }
            Text(
                skyText(state.lang, "docCancel"),
                color = Muted,
                fontSize = 13.sp,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .semantics { contentDescription = "cancelDoc" }
                    .clickable { onEvent(SkyEvent.CancelDoc) },
            )
        }
    }
}

@Composable
private fun DocReviewPane(state: SkyState, top: Dp, nav: Dp, onEvent: (SkyEvent) -> Unit) {
    val selected = state.docReview.count { it.selected }
    Column(
        Modifier
            .fillMaxSize()
            .background(CanvasBg)
            .padding(top = top + 12.dp, start = 16.dp, end = 16.dp, bottom = nav + 12.dp),
    ) {
        Text(skyText(state.lang, "docReview"), color = Ink, fontSize = 22.sp)
        if (state.docReviewTitle.isNotBlank()) {
            Text(state.docReviewTitle, color = Muted, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
        }
        Text(trainEstimate(selected, state.lang), color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp, bottom = 12.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.docReview, key = { it.id }) { point ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Surface, RoundedCornerShape(14.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = point.selected,
                        onCheckedChange = { onEvent(SkyEvent.ToggleDocPoint(point.id)) },
                        colors = CheckboxDefaults.colors(checkedColor = Accent, uncheckedColor = Muted, checkmarkColor = CanvasBg),
                    )
                    Column(Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(point.text, color = Ink, fontSize = 15.sp, lineHeight = 22.sp)
                        if (point.chapter.isNotBlank()) {
                            Text(point.chapter, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
            }
        }
        Text(
            skyText(state.lang, "docTrain"),
            color = CanvasBg,
            fontSize = 15.sp,
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .background(if (selected > 0) Accent else SurfaceHi, Pill)
                .semantics { contentDescription = "trainDocPoints" }
                .clickable(enabled = selected > 0) { onEvent(SkyEvent.TrainDocPoints) }
                .padding(vertical = 12.dp),
            textAlign = TextAlign.Center,
        )
        Text(
            skyText(state.lang, "docSkip"),
            color = Muted,
            fontSize = 14.sp,
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .clickable { onEvent(SkyEvent.DismissDocReview) }
                .padding(vertical = 8.dp),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PassagePane(state: SkyState, top: Dp, onEvent: (SkyEvent) -> Unit) {
    val chip = state.passage ?: return
    Column(
        Modifier
            .fillMaxSize()
            .background(CanvasBg)
            .padding(top = top + 16.dp, start = 20.dp, end = 20.dp, bottom = 20.dp),
    ) {
        Text(chip.label, color = Accent, fontSize = 14.sp)
        Text(
            chip.passage,
            color = Ink,
            fontSize = 17.sp,
            lineHeight = 27.sp,
            modifier = Modifier.padding(top = 16.dp).weight(1f).verticalScroll(rememberScrollState()),
        )
        Text(
            skyText(state.lang, "close"),
            color = Ink,
            fontSize = 15.sp,
            modifier = Modifier
                .padding(top = 12.dp)
                .clickable { onEvent(SkyEvent.ClosePassage) },
        )
    }
}

@Composable
private fun DeleteDocPane(state: SkyState, onEvent: (SkyEvent) -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xCC070910)), contentAlignment = Alignment.Center) {
        Column(
            Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .background(Surface, RoundedCornerShape(16.dp))
                .padding(18.dp),
        ) {
            Text(state.deleteDocTitle, color = Ink, fontSize = 18.sp)
            Text(
                skyText(state.lang, "docDeleteAsk"),
                color = Muted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
            Row(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    skyText(state.lang, "docKeep"),
                    color = Muted,
                    fontSize = 15.sp,
                    modifier = Modifier.clickable { onEvent(SkyEvent.DismissDeleteDoc) },
                )
                Text(
                    skyText(state.lang, "delete"),
                    color = Ink,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .semantics { contentDescription = "confirmDeleteDoc" }
                        .clickable { onEvent(SkyEvent.ConfirmDeleteDoc) },
                )
            }
        }
    }
}
