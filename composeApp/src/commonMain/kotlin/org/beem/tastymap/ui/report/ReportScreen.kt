package org.beem.tastymap.ui.report

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import org.beem.tastymap.core.util.ToastManager
import org.beem.tastymap.data.model.report.ReportReason
import org.beem.tastymap.data.model.report.ReportTargetType
import org.beem.tastymap.domain.model.RelationStatus
import org.beem.tastymap.ui.components.TastyButton
import org.beem.tastymap.ui.components.TastyTextField
import org.beem.tastymap.ui.components.responsiveContentWidth
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.*
private fun ReportTargetType.availableReasons(): List<ReportReason> = when (this) {
    ReportTargetType.USER -> listOf(
        ReportReason.SPAM,
        ReportReason.IMPERSONATION,
        ReportReason.INAPPROPRIATE_CONTENT,
        ReportReason.HARASSMENT,
        ReportReason.SCAM,
        ReportReason.OTHER
    )
    ReportTargetType.POST -> listOf(
        ReportReason.SPAM,
        ReportReason.INAPPROPRIATE_CONTENT,
        ReportReason.HARASSMENT,
        ReportReason.SCAM,
        ReportReason.FALSE_INFO,
        ReportReason.OTHER
    )
    ReportTargetType.COMMENT -> listOf(
        ReportReason.SPAM,
        ReportReason.INAPPROPRIATE_CONTENT,
        ReportReason.HARASSMENT,
        ReportReason.SCAM,
        ReportReason.OTHER
    )
}

private fun ReportReason.toDisplayLabel(targetType: ReportTargetType): StringResource = when (this) {
    ReportReason.SPAM -> when (targetType) {
        ReportTargetType.COMMENT -> Res.string.report_reason_comment_spam
        else -> Res.string.report_reason_spam
    }
    ReportReason.IMPERSONATION -> Res.string.report_reason_impersonation
    ReportReason.INAPPROPRIATE_CONTENT -> when (targetType) {
        ReportTargetType.USER -> Res.string.report_reason_inappropriate
        ReportTargetType.POST -> Res.string.report_reason_post_inappropriate
        ReportTargetType.COMMENT -> Res.string.report_reason_comment_inappropriate
    }
    ReportReason.HARASSMENT -> Res.string.report_reason_harassment
    ReportReason.SCAM -> when (targetType) {
        ReportTargetType.COMMENT -> Res.string.report_reason_comment_scam
        else -> Res.string.report_reason_scam
    }
    ReportReason.FALSE_INFO -> Res.string.report_reason_false_info
    ReportReason.OTHER -> Res.string.support_category_other
}

private fun ReportReason.toIcon(): ImageVector = when (this) {
    ReportReason.SPAM -> Icons.Outlined.ReportGmailerrorred
    ReportReason.IMPERSONATION -> Icons.Outlined.PersonOff
    ReportReason.INAPPROPRIATE_CONTENT -> Icons.Outlined.VisibilityOff
    ReportReason.HARASSMENT -> Icons.Outlined.WarningAmber
    ReportReason.SCAM -> Icons.Outlined.GppBad
    ReportReason.FALSE_INFO -> Icons.Outlined.WrongLocation
    ReportReason.OTHER -> Icons.Outlined.MoreHoriz
}

private fun ReportTargetType.toQuestionLabel(): StringResource = when (this) {
    ReportTargetType.USER -> Res.string.report_question_user
    ReportTargetType.POST -> Res.string.report_question_post
    ReportTargetType.COMMENT -> Res.string.report_question_comment
}

private enum class ReportStep {
    SELECT_REASON,
    ADD_DETAILS,
    SUBMITTED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    targetId: Long,
    targetUsername: String? = null,
    targetUserId: Long? = null,
    targetType: ReportTargetType = ReportTargetType.USER,
    relationStatus: RelationStatus = RelationStatus.NOT_FOLLOWING,
    isFollower: Boolean = false,
    isAlreadyBlocked: Boolean = false,
    navController: NavController,
    onClose: (() -> Unit)? = null,
    onBlockUserClick: (() -> Unit)? = null,
    onUserBlocked: (() -> Unit)? = null,
    viewModel: ReportViewModel = koinViewModel()
) {
    val customColors = LocalCustomColors.current
    val state by viewModel.uiState.collectAsState()
    var currentStep by remember { mutableStateOf(ReportStep.SELECT_REASON) }
    var selectedReason by remember { mutableStateOf<ReportReason?>(null) }
    var description by remember { mutableStateOf("") }


    fun closeScreen() {
        if (onClose != null) onClose() else navController.popBackStack()
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { message ->
            ToastManager.show(message)
            viewModel.clearMessageError()
        }
    }
    LaunchedEffect(state.isBlocked) {
        if (state.isBlocked) {
            when {
                onUserBlocked != null -> onUserBlocked()
                targetType == ReportTargetType.POST && onClose == null -> {
                    navController.popBackStack()
                    navController.popBackStack()
                }
                else -> closeScreen()
            }
        }
    }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            currentStep = ReportStep.SUBMITTED
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.resetState()
        }
    }

    val progress by animateFloatAsState(
        targetValue = when (currentStep) {
            ReportStep.SELECT_REASON -> 0.5f
            ReportStep.ADD_DETAILS -> 1f
            ReportStep.SUBMITTED -> 1f
        },
        animationSpec = tween(350),
        label = "ReportProgress"
    )

    Scaffold(
        containerColor = customColors.background,
        topBar = {
            Column(modifier = Modifier.background(customColors.background)) {
                CenterAlignedTopAppBar(
                    navigationIcon = {
                        if (currentStep != ReportStep.SUBMITTED) {
                            IconButton(
                                onClick = {
                                    if (currentStep == ReportStep.ADD_DETAILS) {
                                        currentStep = ReportStep.SELECT_REASON
                                    } else {
                                        closeScreen()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (currentStep == ReportStep.SELECT_REASON && onClose != null) {
                                        Icons.Default.Close
                                    } else {
                                        Icons.AutoMirrored.Filled.ArrowBack
                                    },
                                    contentDescription = stringResource(
                                        if (currentStep == ReportStep.ADD_DETAILS) Res.string.support_back_cd
                                        else Res.string.report_close_cd
                                    ),
                                    tint = customColors.textPrimary
                                )
                            }
                        }
                    },
                    title = {
                        Text(
                            text = stringResource(Res.string.profile_action_report),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = customColors.textPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.2).sp
                            )
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = customColors.background
                    )
                )

                if (currentStep != ReportStep.SUBMITTED) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = customColors.gourmetOrange,
                        trackColor = customColors.borderLight.copy(alpha = 0.5f)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(customColors.background),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    val isForward = targetState.ordinal > initialState.ordinal
                    val enter = slideInHorizontally(tween(280)) { if (isForward) it / 4 else -it / 4 } + fadeIn(tween(280))
                    val exit = slideOutHorizontally(tween(220)) { if (isForward) -it / 4 else it / 4 } + fadeOut(tween(220))
                    enter togetherWith exit
                },
                modifier = Modifier
                    .responsiveContentWidth()
                    .fillMaxHeight(),
                label = "ReportStepTransition"
            ) { step ->
                when (step) {
                    ReportStep.SELECT_REASON -> {
                        ReasonSelectionStep(
                            targetType = targetType,
                            targetUsername = targetUsername,
                            onReasonSelected = { reason ->
                                selectedReason = reason
                                currentStep = ReportStep.ADD_DETAILS
                            }
                        )
                    }

                    ReportStep.ADD_DETAILS -> {
                        ReportDetailStep(
                            reason = selectedReason ?: ReportReason.OTHER,
                            description = description,
                            isSubmitting = state.isLoading,
                            onDescriptionChange = { if (it.length <= 300) description = it },
                            onSubmitClick = {
                                selectedReason?.let { reason ->
                                    viewModel.createReport(
                                        targetId = targetId,
                                        targetType = targetType,
                                        reason = reason,
                                        description = description
                                    )
                                }
                            },
                            targetType = targetType
                        )
                    }

                    ReportStep.SUBMITTED -> {
                        val blockUserId = if (targetType == ReportTargetType.USER) targetId else targetUserId

                        ReportSuccessStep(
                            targetUsername = targetUsername,
                            showBlockOption = blockUserId != null && !isAlreadyBlocked,
                            isBlocking = state.isBlocking,
                            onBlockClick = {
                                if (onBlockUserClick != null) {
                                    onBlockUserClick()
                                    closeScreen()
                                } else if (blockUserId != null) {
                                    viewModel.blockUser(
                                        targetId = blockUserId,
                                        currentRelationStatus = relationStatus,
                                        isFollower = isFollower
                                    )
                                }
                            },
                            onDoneClick = { closeScreen() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReasonSelectionStep(
    targetType: ReportTargetType,
    targetUsername: String?,
    onReasonSelected: (ReportReason) -> Unit
) {
    val customColors = LocalCustomColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (!targetUsername.isNullOrBlank()) {
                    Surface(
                        color = customColors.surfaceVariant,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, customColors.borderLight.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "@$targetUsername",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = customColors.textSecondary,
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text(
                    text = stringResource(targetType.toQuestionLabel()),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = customColors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        letterSpacing = (-0.4).sp,
                        lineHeight = 28.sp
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = customColors.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, customColors.borderLight.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = customColors.gourmetOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(Res.string.report_privacy_note),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = customColors.textSecondary,
                                lineHeight = 18.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        items(targetType.availableReasons()) { reason ->
            Surface(
                onClick = { onReasonSelected(reason) },
                color = customColors.background,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, customColors.borderLight.copy(alpha = 0.85f)),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(customColors.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = reason.toIcon(),
                            contentDescription = null,
                            tint = customColors.textPrimary.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Text(
                        text = stringResource(reason.toDisplayLabel(targetType)),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = customColors.textPrimary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = customColors.textTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportDetailStep(
    reason: ReportReason,
    description: String,
    isSubmitting: Boolean,
    targetType: ReportTargetType,
    onDescriptionChange: (String) -> Unit,
    onSubmitClick: () -> Unit
) {
    val customColors = LocalCustomColors.current
    val maxCharCount = 300

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Seçilen Sebep Kartı
            Surface(
                color = customColors.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, customColors.borderLight.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(customColors.gourmetOrange.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = reason.toIcon(),
                            contentDescription = null,
                            tint = customColors.gourmetOrange,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = stringResource(Res.string.report_selected_reason_label),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = customColors.textSecondary
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(reason.toDisplayLabel(targetType)),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = customColors.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TastyTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = stringResource(Res.string.report_details_label),
                placeholder = stringResource(Res.string.report_details_placeholder),
                singleLine = false,
                minLines = 5,
                maxLines = 7
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "${description.length} / $maxCharCount",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = if (description.length >= maxCharCount) customColors.error else customColors.textTertiary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TastyButton(
            text = stringResource(Res.string.report_submit_button),
            onClick = onSubmitClick,
            isPrimary = true,
            isLoading = isSubmitting,
            backcolor = customColors.gourmetOrange,
            textcolor = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun ReportSuccessStep(
    targetUsername: String?,
    showBlockOption: Boolean,
    isBlocking: Boolean,
    onBlockClick: () -> Unit,
    onDoneClick: () -> Unit
) {
    val customColors = LocalCustomColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(CircleShape)
                .background(customColors.gourmetOrange.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(customColors.gourmetOrange.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = customColors.gourmetOrange,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(Res.string.report_success_title),
            style = MaterialTheme.typography.headlineSmall.copy(
                color = customColors.textPrimary,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(Res.string.report_success_subtitle),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = customColors.textSecondary,
                lineHeight = 22.sp
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        if (showBlockOption) {
            Spacer(modifier = Modifier.height(32.dp))
            Surface(
                onClick = { if (!isBlocking) onBlockClick() },
                enabled = !isBlocking,
                color = customColors.red.copy(alpha = 0.06f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, customColors.red.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(customColors.red.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = null,
                            tint = customColors.red,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (!targetUsername.isNullOrBlank()) {
                                stringResource(Res.string.report_block_user_named, targetUsername)
                            } else {
                                stringResource(Res.string.report_block_user_generic)
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = customColors.red,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(Res.string.report_block_user_desc),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = customColors.textSecondary
                            )
                        )
                    }
                    if (isBlocking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = customColors.red,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = customColors.red.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        TastyButton(
            text = stringResource(Res.string.report_done_button),
            onClick = onDoneClick,
            isPrimary = true,
            backcolor = customColors.navy,
            textcolor = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )
    }
}