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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.adonis.stackoverflow.android.R
import com.adonis.stackoverflow.android.ui.components.NoNetworkDialog
import com.adonis.stackoverflow.android.ui.theme.AcceptedGreen
import com.adonis.stackoverflow.android.ui.theme.LinkBlue
import com.adonis.stackoverflow.android.ui.theme.StackOverflowOrange
import com.adonis.stackoverflow.android.ui.theme.TagBackground
import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.presentation.detail.AnswerSortOrder
import com.adonis.stackoverflow.presentation.detail.DetailEffect
import com.adonis.stackoverflow.presentation.detail.DetailError
import com.adonis.stackoverflow.presentation.detail.DetailIntent
import com.adonis.stackoverflow.presentation.detail.DetailState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var showNetworkDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(state.error) {
        if (state.error is DetailError.NetworkUnavailable) {
            showNetworkDialog = true
        }
    }
    
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is DetailEffect.NavigateBack -> onNavigateBack()
            }
        }
    }
    
    if (showNetworkDialog) {
        NoNetworkDialog(
            onDismiss = {
                showNetworkDialog = false
                viewModel.onIntent(DetailIntent.ClearError)
            },
            onRetry = { viewModel.onIntent(DetailIntent.Retry) }
        )
    }
    
    Scaffold(
        topBar = {
            DetailTopBar(
                onBackClick = { viewModel.onIntent(DetailIntent.NavigateBack) }
            )
        }
    ) { paddingValues ->
        DetailContent(
            state = state,
            onSortOrderChange = { viewModel.onIntent(DetailIntent.ChangeSortOrder(it)) },
            onRetry = { viewModel.onIntent(DetailIntent.Retry) },
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailTopBar(
    onBackClick: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = "stackoverflow",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_navigate_back)
                )
            }
        },
        actions = {
            IconButton(onClick = { }) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = stringResource(R.string.cd_menu)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
private fun DetailContent(
    state: DetailState,
    onSortOrderChange: (AnswerSortOrder) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        state.isLoading && state.answers.isEmpty() -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = StackOverflowOrange,
                    modifier = Modifier.semantics { 
                        contentDescription = "Loading answers" 
                    }
                )
            }
        }
        state.error != null && state.error !is DetailError.NetworkUnavailable -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (state.error) {
                            is DetailError.ApiError -> 
                                (state.error as DetailError.ApiError).message
                            is DetailError.Unknown -> 
                                stringResource(R.string.error_generic)
                            else -> ""
                        },
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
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
                    .padding(horizontal = 16.dp)
            ) {
                state.question?.let { question ->
                    item(key = "question_header") {
                        QuestionHeader(question = question)
                    }
                    
                    item(key = "answers_section_header") {
                        AnswersSectionHeader(
                            answerCount = state.answers.size,
                            sortOrder = state.sortOrder,
                            onSortOrderChange = onSortOrderChange
                        )
                    }
                }
                
                items(
                    items = state.sortedAnswers,
                    key = { it.id }
                ) { answer ->
                    AnswerItem(answer = answer)
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
                
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionHeader(question: Question) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = question.title,
            style = MaterialTheme.typography.titleLarge,
            color = LinkBlue
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = question.author.profileImageUrl,
                contentDescription = stringResource(
                    R.string.cd_user_avatar, 
                    question.author.displayName
                ),
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = question.author.displayName,
                style = MaterialTheme.typography.bodyMedium,
                color = LinkBlue
            )
            question.author.reputation?.let { rep ->
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatReputation(rep),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "asked ${question.askedDate}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        HtmlText(
            html = question.bodyHtml,
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            question.tags.forEach { tag ->
                TagChip(tag = tag)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun TagChip(tag: String) {
    Box(
        modifier = Modifier
            .background(
                color = TagBackground,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = tag,
            style = MaterialTheme.typography.labelSmall,
            color = LinkBlue
        )
    }
}

@Composable
private fun AnswersSectionHeader(
    answerCount: Int,
    sortOrder: AnswerSortOrder,
    onSortOrderChange: (AnswerSortOrder) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$answerCount Answers",
            style = MaterialTheme.typography.titleMedium
        )
        
        Box {
            Row(
                modifier = Modifier
                    .clickable { expanded = true }
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sortOrder.displayName,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.cd_sort_dropdown),
                    modifier = Modifier.size(20.dp)
                )
            }
            
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                AnswerSortOrder.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(text = option.displayName) },
                        onClick = {
                            onSortOrderChange(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnswerItem(answer: Answer) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = answer.author.profileImageUrl,
                    contentDescription = stringResource(
                        R.string.cd_user_avatar,
                        answer.author.displayName
                    ),
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = answer.author.displayName,
                        style = MaterialTheme.typography.bodyMedium,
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
            
            if (answer.isAccepted) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(R.string.cd_accepted_answer),
                        tint = AcceptedGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Accepted",
                        style = MaterialTheme.typography.labelMedium,
                        color = AcceptedGreen
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "answered ${answer.createdDate}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        HtmlText(
            html = answer.bodyHtml,
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${answer.voteCount} votes",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HtmlText(
    html: String,
    modifier: Modifier = Modifier
) {
    // Convert HTML to plain text for display
    // A production app would use a WebView or rich text renderer
    val plainText = remember(html) {
        Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT).toString().trim()
    }
    
    Text(
        text = plainText,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
    )
}

private fun formatReputation(reputation: Int): String {
    return when {
        reputation >= 1_000_000 -> "${reputation / 1_000_000}m"
        reputation >= 1_000 -> "${reputation / 1_000}k"
        else -> reputation.toString()
    }
}

private val AnswerSortOrder.displayName: String
    get() = when (this) {
        AnswerSortOrder.ACTIVE -> "Active"
        AnswerSortOrder.OLDEST -> "Oldest"
        AnswerSortOrder.VOTES -> "Votes"
    }
