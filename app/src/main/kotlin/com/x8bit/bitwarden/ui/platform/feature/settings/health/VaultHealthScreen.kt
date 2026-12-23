package com.x8bit.bitwarden.ui.platform.feature.settings.health

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bitwarden.ui.platform.base.util.EventsEffect
import com.bitwarden.ui.platform.base.util.cardStyle
import com.bitwarden.ui.platform.base.util.standardHorizontalMargin
import com.bitwarden.ui.platform.components.appbar.BitwardenTopAppBar
import com.bitwarden.ui.platform.components.button.BitwardenFilledButton
import com.bitwarden.ui.platform.components.content.BitwardenLoadingContent
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.components.model.CardStyle
import com.bitwarden.ui.platform.components.scaffold.BitwardenScaffold
import com.bitwarden.ui.platform.components.util.rememberVectorPainter
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.resource.BitwardenPlurals
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.x8bit.bitwarden.data.vault.manager.health.VaultHealthIssue
import com.x8bit.bitwarden.data.vault.manager.health.VaultHealthReport
import com.x8bit.bitwarden.ui.platform.components.listitem.BitwardenListItem
import kotlinx.collections.immutable.persistentListOf

private const val FULL_SCORE: Float = 100f
private const val GOOD_SCORE: Int = 80
private const val MEDIUM_SCORE: Int = 50

/**
 * Shows how safe the saved passwords are.
 */
@Composable
fun VaultHealthScreen(
    onNavigateBack: () -> Unit,
    onNavigateToLogin: (id: String) -> Unit,
    viewModel: VaultHealthViewModel = hiltViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()
    EventsEffect(viewModel = viewModel) { event ->
        when (event) {
            VaultHealthEvent.NavigateBack -> onNavigateBack()
            is VaultHealthEvent.NavigateToItem -> onNavigateToLogin(event.id)
        }
    }
    LifecycleResumeEffect(viewModel) {
        viewModel.trySendAction(VaultHealthAction.Resume)
        onPauseOrDispose { }
    }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    BitwardenScaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            BitwardenTopAppBar(
                title = stringResource(id = BitwardenString.yolo_health_title),
                scrollBehavior = scrollBehavior,
                navigationIcon = rememberVectorPainter(id = BitwardenDrawable.ic_back),
                navigationIconContentDescription = stringResource(id = BitwardenString.back),
                onNavigationIconClick = { viewModel.trySendAction(VaultHealthAction.BackClick) },
            )
        },
    ) {
        val report = state.report
        if (report == null) {
            BitwardenLoadingContent(
                text = stringResource(id = BitwardenString.yolo_health_checking),
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            VaultHealthContent(
                report = report,
                leakCheck = state.leakCheck,
                onLeakCheckClick = { viewModel.trySendAction(VaultHealthAction.LeakCheckClick) },
                onItemClick = { viewModel.trySendAction(VaultHealthAction.ItemClick(id = it)) },
            )
        }
    }
}

@Composable
private fun VaultHealthContent(
    report: VaultHealthReport,
    leakCheck: LeakCheckState,
    onLeakCheckClick: () -> Unit,
    onItemClick: (id: String) -> Unit,
) {
    val resources = LocalResources.current
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item(key = "score") {
            Spacer(modifier = Modifier.height(height = 12.dp))
            ScoreCard(
                report = report,
                modifier = Modifier
                    .standardHorizontalMargin()
                    .fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(height = 8.dp))
        }
        item(key = "leaks") {
            LeakCard(
                leakCheck = leakCheck,
                onClick = onLeakCheckClick,
                modifier = Modifier
                    .standardHorizontalMargin()
                    .fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(height = 13.dp))
        }
        items(items = report.items, key = { it.id }) { item ->
            BitwardenListItem(
                label = item.name,
                secondSupportingLabel = item.username,
                supportingLabel = item
                    .issues
                    .joinToString(separator = " · ") { resources.getString(it.labelRes) },
                startIcon = IconData.Local(iconRes = BitwardenDrawable.ic_globe),
                onClick = { onItemClick(item.id) },
                selectionDataList = persistentListOf(),
                cardStyle = CardStyle.Full,
                modifier = Modifier
                    .animateItem()
                    .testTag(tag = "VaultHealthItem")
                    .fillMaxWidth()
                    .standardHorizontalMargin(),
            )
        }
        item(key = "bottom") {
            Spacer(modifier = Modifier.height(height = 16.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun ScoreCard(
    report: VaultHealthReport,
    modifier: Modifier = Modifier,
) {
    val score = report.score
    val color = when {
        score >= GOOD_SCORE -> BitwardenTheme.colorScheme.status.strong
        score >= MEDIUM_SCORE -> BitwardenTheme.colorScheme.status.weak2
        else -> BitwardenTheme.colorScheme.status.error
    }
    val progress by animateFloatAsState(
        targetValue = score / FULL_SCORE,
        label = "health_score",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.cardStyle(
            cardStyle = CardStyle.Full,
            paddingHorizontal = 20.dp,
            paddingVertical = 20.dp,
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                color = color,
                trackColor = BitwardenTheme.colorScheme.background.tertiary,
                strokeWidth = 10.dp,
                strokeCap = StrokeCap.Round,
                modifier = Modifier.size(size = 96.dp),
            )
            Text(
                text = score.toString(),
                style = BitwardenTheme.typography.headlineLarge,
                color = BitwardenTheme.colorScheme.text.primary,
            )
        }
        Spacer(modifier = Modifier.width(width = 20.dp))
        Column(modifier = Modifier.weight(weight = 1f)) {
            Text(
                text = pluralStringResource(
                    id = BitwardenPlurals.yolo_health_checked,
                    count = report.checkedCount,
                    report.checkedCount,
                ),
                style = BitwardenTheme.typography.titleMedium,
                color = BitwardenTheme.colorScheme.text.primary,
            )
            VaultHealthIssue
                .entries
                .map { it to report.count(issue = it) }
                .filter { (_, count) -> count > 0 }
                .forEach { (issue, count) ->
                    Text(
                        text = "${stringResource(id = issue.labelRes)}: $count",
                        style = BitwardenTheme.typography.bodyMedium,
                        color = BitwardenTheme.colorScheme.text.secondary,
                    )
                }
            if (report.items.isEmpty()) {
                Text(
                    text = stringResource(id = BitwardenString.yolo_health_no_issues),
                    style = BitwardenTheme.typography.bodyMedium,
                    color = BitwardenTheme.colorScheme.text.secondary,
                )
            }
        }
    }
}

@Composable
private fun LeakCard(
    leakCheck: LeakCheckState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.cardStyle(
            cardStyle = CardStyle.Full,
            paddingHorizontal = 20.dp,
            paddingVertical = 16.dp,
        ),
    ) {
        Text(
            text = stringResource(
                id = when (leakCheck) {
                    LeakCheckState.NOT_STARTED,
                    LeakCheckState.RUNNING,
                        -> BitwardenString.yolo_health_leaks_description

                    LeakCheckState.DONE -> BitwardenString.yolo_health_leaks_done
                    LeakCheckState.INCOMPLETE -> BitwardenString.yolo_health_leaks_incomplete
                },
            ),
            style = BitwardenTheme.typography.bodyMedium,
            color = BitwardenTheme.colorScheme.text.secondary,
        )
        if (leakCheck != LeakCheckState.DONE) {
            Spacer(modifier = Modifier.height(height = 12.dp))
            BitwardenFilledButton(
                label = stringResource(
                    id = if (leakCheck == LeakCheckState.RUNNING) {
                        BitwardenString.yolo_health_leaks_running
                    } else {
                        BitwardenString.yolo_health_leaks_button
                    },
                ),
                onClick = onClick,
                isEnabled = leakCheck != LeakCheckState.RUNNING,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@get:StringRes
private val VaultHealthIssue.labelRes: Int
    get() = when (this) {
        VaultHealthIssue.LEAKED -> BitwardenString.yolo_issue_leaked
        VaultHealthIssue.REUSED -> BitwardenString.yolo_issue_reused
        VaultHealthIssue.WEAK -> BitwardenString.yolo_issue_weak
        VaultHealthIssue.INSECURE_URL -> BitwardenString.yolo_issue_insecure_url
        VaultHealthIssue.OLD -> BitwardenString.yolo_issue_old
    }
