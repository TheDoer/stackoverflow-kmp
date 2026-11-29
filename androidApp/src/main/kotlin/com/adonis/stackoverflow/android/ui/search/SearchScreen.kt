package com.adonis.stackoverflow.android.ui.search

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import com.adonis.stackoverflow.android.R
import com.adonis.stackoverflow.android.ui.components.NoNetworkDialog
import com.adonis.stackoverflow.android.ui.theme.AcceptedGreen
import com.adonis.stackoverflow.android.ui.theme.Dimens
import com.adonis.stackoverflow.android.ui.theme.LinkBlue
import com.adonis.stackoverflow.android.ui.theme.StackOverflowOrange
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.presentation.search.SearchEffect
import com.adonis.stackoverflow.presentation.search.SearchError
import com.adonis.stackoverflow.presentation.search.SearchIntent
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
        if (uiState.error is SearchError.NetworkUnavailable) {
            showNetworkDialog = true
        }
    }
    
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SearchEffect.NavigateToDetail -> onNavigateToDetail(effect.question)
            }
        }
    }
    
    if (showNetworkDialog) {
        NoNetworkDialog(
            onDismiss = {
                showNetworkDialog = false
                viewModel.onIntent(SearchIntent.ClearError)
            },
            onRetry = { viewModel.onIntent(SearchIntent.Retry) }
        )
    }
    
    Scaffold(
        topBar = { SearchTopBar() }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = Dimens.spacingLarge)
        ) {
            Spacer(modifier = Modifier.height(Dimens.spacingSmall))
            
            SearchBar(
                query = uiState.query,
                onQueryChange = { viewModel.onIntent(SearchIntent.UpdateQuery(it)) },
                onSearch = { viewModel.onIntent(SearchIntent.Search) }
            )
            
            Spacer(modifier = Modifier.height(Dimens.spacingLarge))
            
            SearchContent(
                uiState = uiState,
                onQuestionClick = { viewModel.onIntent(SearchIntent.SelectQuestion(it)) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchTopBar() {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
        },
        navigationIcon = {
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
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(R.string.search_hint)) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = StackOverflowOrange
            )
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        singleLine = true,
        shape = RoundedCornerShape(Dimens.cornerRadiusSmall),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = StackOverflowOrange,
            unfocusedBorderColor = StackOverflowOrange,
            cursorColor = StackOverflowOrange
        )
    )
}

@Composable
private fun SearchContent(
    uiState: SearchUiState,
    onQuestionClick: (Question) -> Unit
) {
    val loadingDescription = stringResource(R.string.cd_loading)
    
    when {
        uiState.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = StackOverflowOrange,
                    modifier = Modifier.semantics { contentDescription = loadingDescription }
                )
            }
        }
        uiState.error != null && uiState.error !is SearchError.NetworkUnavailable -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (val error = uiState.error) {
                        is SearchError.ApiError -> error.message
                        is SearchError.Unknown -> stringResource(R.string.error_generic)
                        else -> ""
                    },
                    color = MaterialTheme.colorScheme.error
                )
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
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Dimens.spacingXSmall)) {
                items(items = uiState.questions, key = { it.id }) { question ->
                    QuestionListItem(
                        question = question,
                        onClick = { onQuestionClick(question) }
                    )
                }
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
            .semantics(mergeDescendants = true) {
                contentDescription = fullDescription
                role = Role.Button
            }
            .clickable(onClick = onClick)
            .padding(vertical = Dimens.listItemVerticalPadding),
        verticalAlignment = Alignment.Top
    ) {
        if (question.hasAcceptedAnswer) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = AcceptedGreen,
                modifier = Modifier.size(Dimens.iconMedium)
            )
        } else {
            Spacer(modifier = Modifier.size(Dimens.iconMedium))
        }
        
        Spacer(modifier = Modifier.width(Dimens.spacingSmall))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = question.title,
                style = MaterialTheme.typography.bodyMedium,
                color = LinkBlue,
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
                text = stringResource(R.string.asked_by, question.askedDate, question.author.displayName),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.width(Dimens.spacingSmall))
        
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.clearAndSetSemantics { }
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
            modifier = Modifier.size(Dimens.iconMedium)
        )
    }
}
