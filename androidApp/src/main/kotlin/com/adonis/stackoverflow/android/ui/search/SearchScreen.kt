package com.adonis.stackoverflow.android.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.adonis.stackoverflow.android.R
import com.adonis.stackoverflow.android.ui.components.NoNetworkDialog
import com.adonis.stackoverflow.android.ui.theme.Dimens
import com.adonis.stackoverflow.android.ui.theme.LinkBlue
import com.adonis.stackoverflow.android.ui.theme.StackOverflowOrange
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.model.displayMessage
import com.adonis.stackoverflow.domain.model.isNetworkError
import com.adonis.stackoverflow.presentation.common.toFormattedDate
import com.adonis.stackoverflow.presentation.search.SearchUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onNavigateToDetail: (Question) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showNetworkDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(uiState.error) {
        if (uiState.error?.isNetworkError == true) {
            showNetworkDialog = true
        }
    }
    
    LaunchedEffect(Unit) {
        viewModel.navigateToDetail.collect { question ->
            onNavigateToDetail(question)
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
        topBar = { SearchTopBar() }
    ) { paddingValues ->
        SearchScreenContent(
            uiState = uiState,
            onQueryChange = { viewModel.updateQuery(it) },
            onSearch = { viewModel.search() },
            onQuestionClick = { viewModel.selectQuestion(it) },
            onRetry = { viewModel.retry() },
            onLoadMore = { viewModel.loadMore() },
            onRetryLoadMore = { viewModel.retryLoadMore() },
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun SearchScreenContent(
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onQuestionClick: (Question) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        SearchBar(
            query = uiState.query,
            onQueryChange = onQueryChange,
            onSearch = onSearch,
            modifier = Modifier.padding(horizontal = Dimens.spacingLarge)
        )
        
        Spacer(modifier = Modifier.height(Dimens.spacingMedium))
        
        SearchContent(
            uiState = uiState,
            onQuestionClick = onQuestionClick,
            onRetry = onRetry,
            onLoadMore = onLoadMore,
            onRetryLoadMore = onRetryLoadMore
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchTopBar() {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_stackoverflow_logo),
                    contentDescription = null,
                    tint = StackOverflowOrange,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(Dimens.spacingSmall))
                Text(
                    text = stringResource(R.string.app_title_stack),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = stringResource(R.string.app_title_overflow),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.cornerRadiusSmall))
            .background(StackOverflowOrange)
            .padding(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dimens.cornerRadiusSmall))
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingMedium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = StackOverflowOrange,
                modifier = Modifier.size(Dimens.iconMedium)
            )
            Spacer(modifier = Modifier.width(Dimens.spacingSmall))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .testTag("searchField"),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                cursorBrush = SolidColor(StackOverflowOrange),
                decorationBox = { innerTextField ->
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}

@Composable
private fun SearchContent(
    uiState: SearchUiState,
    onQuestionClick: (Question) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit
) {
    val loadingDescription = stringResource(R.string.cd_loading)
    val error = uiState.error
    
    when {
        uiState.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = StackOverflowOrange,
                    modifier = Modifier
                        .testTag("loadingIndicator")
                        .semantics { contentDescription = loadingDescription }
                )
            }
        }
        error != null && !error.isNetworkError -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = error.displayMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacingLarge))
                    OutlinedButton(onClick = onRetry) {
                        Text(text = stringResource(R.string.retry))
                    }
                }
            }
        }
        uiState.isEmpty -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.search_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(Dimens.spacingSmall))
                    Text(
                        text = stringResource(R.string.search_empty_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        uiState.questions.isEmpty() && uiState.query.isEmpty() -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.search_initial_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        else -> {
            LazyColumn(modifier = Modifier.testTag("questionList")) {
                items(items = uiState.questions, key = { it.id }) { question ->
                    QuestionListItem(
                        question = question,
                        onClick = { onQuestionClick(question) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                
                if (uiState.hasMore || uiState.loadMoreError != null) {
                    item(key = "load_more") {
                        val loadMoreError = uiState.loadMoreError
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = Dimens.spacingLarge),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                loadMoreError != null -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = loadMoreError.displayMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        Spacer(modifier = Modifier.height(Dimens.spacingSmall))
                                        TextButton(onClick = onRetryLoadMore) {
                                            Text(text = stringResource(R.string.retry))
                                        }
                                    }
                                }
                                uiState.isLoadingMore -> {
                                    CircularProgressIndicator(
                                        color = StackOverflowOrange,
                                        modifier = Modifier.size(Dimens.iconLarge)
                                    )
                                }
                                uiState.hasMore -> {
                                    LaunchedEffect(Unit) {
                                        onLoadMore()
                                    }
                                }
                            }
                        }
                    }
                }
                
                item { Spacer(modifier = Modifier.height(Dimens.spacingLarge)) }
            }
        }
    }
}

@Composable
private fun QuestionListItem(
    question: Question,
    onClick: () -> Unit
) {
    val acceptedText = if (question.hasAcceptedAnswer) {
        stringResource(R.string.cd_accepted_answer) + ". "
    } else ""
    val statsText = stringResource(
        R.string.cd_question_stats,
        question.answerCount,
        question.voteCount,
        question.viewCount
    )
    val fullDescription = "$acceptedText${question.title}. $statsText"
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("questionItem_${question.id}")
            .semantics(mergeDescendants = true) {
                contentDescription = fullDescription
                role = Role.Button
            }
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.spacingLarge, vertical = Dimens.listItemVerticalPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (question.hasAcceptedAnswer) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = StackOverflowOrange,
                modifier = Modifier.size(Dimens.iconMedium)
            )
        } else {
            Spacer(modifier = Modifier.size(Dimens.iconMedium))
        }
        
        Spacer(modifier = Modifier.width(Dimens.spacingSmall))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = LinkBlue)) {
                        append("Q: ")
                    }
                    withStyle(style = SpanStyle(color = LinkBlue)) {
                        append(question.title)
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(Dimens.spacingXSmall))
            
            Text(
                text = question.bodyPreview,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(Dimens.spacingSmall))
            
            Text(
                text = buildAnnotatedString {
                    append("asked ${question.askedTimestamp.toFormattedDate()} by ")
                    withStyle(style = SpanStyle(color = LinkBlue)) {
                        append(question.author.displayName)
                    }
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.width(Dimens.spacingSmall))
        
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.clearAndSetSemantics { },
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingXSmall)
        ) {
            Text(
                text = pluralStringResource(R.plurals.answers_count, question.answerCount, question.answerCount),
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = pluralStringResource(R.plurals.votes_count, question.voteCount, question.voteCount),
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = pluralStringResource(R.plurals.views_count, question.viewCount, question.viewCount),
                style = MaterialTheme.typography.labelSmall
            )
        }
        
        Spacer(modifier = Modifier.width(Dimens.spacingXSmall))
        
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(Dimens.iconMedium)
                .align(Alignment.CenterVertically)
        )
    }
}
