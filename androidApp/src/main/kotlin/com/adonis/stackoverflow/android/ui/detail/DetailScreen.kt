package com.adonis.stackoverflow.android.ui.detail

import android.text.Html
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.adonis.stackoverflow.android.R
import com.adonis.stackoverflow.android.ui.components.NoNetworkDialog
import com.adonis.stackoverflow.android.ui.theme.AcceptedGreen
import com.adonis.stackoverflow.android.ui.theme.Dimens
import com.adonis.stackoverflow.android.ui.theme.LinkBlue
import com.adonis.stackoverflow.android.ui.theme.StackOverflowOrange
import com.adonis.stackoverflow.android.ui.theme.TagBackground
import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.presentation.detail.AnswerSortOrder
import com.adonis.stackoverflow.presentation.detail.DetailError
import com.adonis.stackoverflow.presentation.detail.DetailUiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showNetworkDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(uiState.error) {
        if (uiState.error is DetailError.NetworkUnavailable) {
            showNetworkDialog = true
        }
    }
    
    LaunchedEffect(Unit) {
        viewModel.navigateBack.collect {
            onNavigateBack()
        }
    }
    
    if (showNetworkDialog) {
        NoNetworkDialog(
            onDismiss = {
                showNetworkDialog = false
                viewModel.clearError()
            },
            onRetry = { viewModel.retry() }
        )
    }
    
    Scaffold(
        topBar = {
            DetailTopBar(onBackClick = { viewModel.navigateBack() })
        }
    ) { paddingValues ->
        DetailContent(
            uiState = uiState,
            onSortOrderChange = { viewModel.changeSortOrder(it) },
            onRetry = { viewModel.retry() },
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailTopBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.detail_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
        },
        navigationIcon = {
            TextButton(onClick = onBackClick) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = LinkBlue
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.back),
                        color = LinkBlue
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
private fun DetailContent(
    uiState: DetailUiState,
    onSortOrderChange: (AnswerSortOrder) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val loadingDescription = stringResource(R.string.cd_loading_answers)
    
    when {
        uiState.isLoading && uiState.answers.isEmpty() -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = StackOverflowOrange,
                    modifier = Modifier.semantics { contentDescription = loadingDescription }
                )
            }
        }
        uiState.error != null && uiState.error !is DetailError.NetworkUnavailable -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (uiState.error) {
                            is DetailError.ApiError -> (uiState.error as DetailError.ApiError).message
                            is DetailError.Unknown -> stringResource(R.string.error_generic)
                            else -> ""
                        },
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacingLarge))
                    OutlinedButton(onClick = onRetry) {
                        Text(text = stringResource(R.string.retry))
                    }
                }
            }
        }
        else -> {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = Dimens.spacingLarge)
            ) {
                uiState.question?.let { question ->
                    item(key = "question_header") {
                        QuestionHeader(question = question, tags = question.tags.toImmutableList())
                    }
                    
                    item(key = "answers_section_header") {
                        AnswersSectionHeader(
                            answerCount = uiState.answers.size,
                            sortOrder = uiState.sortOrder,
                            onSortOrderChange = onSortOrderChange
                        )
                    }
                }
                
                items(items = uiState.sortedAnswers, key = { it.id }) { answer ->
                    AnswerItem(answer = answer)
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = Dimens.spacingMedium),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
                
                item { Spacer(modifier = Modifier.height(Dimens.spacingLarge)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionHeader(question: Question, tags: ImmutableList<String>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(Dimens.spacingMedium))
        
        Text(
            text = question.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() }
        )
        
        Spacer(modifier = Modifier.height(Dimens.spacingMedium))
        
        Text(
            text = stringResource(R.string.question_metadata, question.viewCount),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(Dimens.spacingLarge))
        
        HtmlText(html = question.bodyHtml, modifier = Modifier.fillMaxWidth())
        
        Spacer(modifier = Modifier.height(Dimens.spacingLarge))
        
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
        ) {
            tags.forEach { tag -> TagChip(tag = tag) }
        }
        
        Spacer(modifier = Modifier.height(Dimens.spacingLarge))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.asked_full, question.askedDate),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.height(Dimens.spacingSmall))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = question.author.profileImageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(Dimens.avatarMedium)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(Dimens.spacingSmall))
            Column {
                Text(
                    text = question.author.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LinkBlue
                )
                question.author.reputation?.let { rep ->
                    Text(
                        text = formatReputation(rep),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(Dimens.spacingLarge))
        
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun TagChip(tag: String) {
    Box(
        modifier = Modifier
            .background(color = StackOverflowOrange.copy(alpha = 0.15f), shape = RoundedCornerShape(Dimens.cornerRadiusSmall))
            .border(1.dp, StackOverflowOrange.copy(alpha = 0.3f), RoundedCornerShape(Dimens.cornerRadiusSmall))
            .padding(horizontal = Dimens.spacingSmall, vertical = Dimens.spacingXSmall)
    ) {
        Text(
            text = tag,
            style = MaterialTheme.typography.labelSmall,
            color = StackOverflowOrange
        )
    }
}

@Composable
private fun AnswersSectionHeader(
    answerCount: Int,
    sortOrder: AnswerSortOrder,
    onSortOrderChange: (AnswerSortOrder) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.spacingLarge),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = pluralStringResource(R.plurals.answers_header, answerCount, answerCount),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        
        SegmentedControl(
            options = AnswerSortOrder.entries,
            selectedOption = sortOrder,
            onOptionSelected = onSortOrderChange,
            labelProvider = { it.displayName() }
        )
    }
}

@Composable
private fun <T> SegmentedControl(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    labelProvider: @Composable (T) -> String
) {
    Row(
        modifier = Modifier
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(Dimens.cornerRadiusSmall)
            )
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selectedOption
            val backgroundColor = if (isSelected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.surface
            }
            val textColor = if (isSelected) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.onSurface
            }
            
            Box(
                modifier = Modifier
                    .background(
                        color = backgroundColor,
                        shape = when (index) {
                            0 -> RoundedCornerShape(topStart = Dimens.cornerRadiusSmall, bottomStart = Dimens.cornerRadiusSmall)
                            options.lastIndex -> RoundedCornerShape(topEnd = Dimens.cornerRadiusSmall, bottomEnd = Dimens.cornerRadiusSmall)
                            else -> RoundedCornerShape(0.dp)
                        }
                    )
                    .clickable { onOptionSelected(option) }
                    .padding(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingSmall),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelProvider(option),
                    style = MaterialTheme.typography.labelMedium,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun AnswerItem(answer: Answer) {
    val acceptedText = if (answer.isAccepted) stringResource(R.string.accepted) + ". " else ""
    val votesText = pluralStringResource(R.plurals.votes_count, answer.voteCount, answer.voteCount)
    val answerDescription = "${acceptedText}Answer by ${answer.author.displayName}. $votesText"
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = answerDescription }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(end = Dimens.spacingMedium)
                .clearAndSetSemantics { }
        ) {
            Text(
                text = answer.voteCount.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Votes",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (answer.isAccepted) {
                Spacer(modifier = Modifier.height(Dimens.spacingSmall))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = AcceptedGreen,
                    modifier = Modifier.size(Dimens.iconMedium)
                )
            }
        }
        
        Column(modifier = Modifier.weight(1f)) {
            HtmlText(html = answer.bodyHtml, modifier = Modifier.fillMaxWidth())
            
            Spacer(modifier = Modifier.height(Dimens.spacingMedium))
            
            Text(
                text = stringResource(R.string.answered_full, answer.createdDate),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(Dimens.spacingSmall))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = answer.author.profileImageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(Dimens.avatarSmall)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(Dimens.spacingSmall))
                Column {
                    Text(
                        text = answer.author.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = LinkBlue
                    )
                    answer.author.reputation?.let { rep ->
                        Text(
                            text = formatReputation(rep),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HtmlText(html: String, modifier: Modifier = Modifier) {
    val plainText = remember(html) {
        Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT).toString().trim()
    }
    Text(text = plainText, style = MaterialTheme.typography.bodyMedium, modifier = modifier)
}

private fun formatReputation(reputation: Int): String = when {
    reputation >= 1_000_000 -> "${reputation / 1_000_000}m"
    reputation >= 1_000 -> "${reputation / 1_000}k"
    else -> reputation.toString()
}

@Composable
private fun AnswerSortOrder.displayName(): String = when (this) {
    AnswerSortOrder.ACTIVE -> stringResource(R.string.sort_active)
    AnswerSortOrder.OLDEST -> stringResource(R.string.sort_oldest)
    AnswerSortOrder.VOTES -> stringResource(R.string.sort_votes)
}
