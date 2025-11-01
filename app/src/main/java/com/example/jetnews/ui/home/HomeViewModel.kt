/*
 * Copyright 2021 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.jetnews.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.jetnews.R
import com.example.jetnews.data.Result
import com.example.jetnews.data.posts.PostsRepository
import com.example.jetnews.model.Post
import com.example.jetnews.model.PostsFeed
import com.example.jetnews.utils.ErrorMessage
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI state for the Home route.
 *
 * This is derived from [HomeViewModelState], but split into two possible subclasses to more
 * precisely represent the state available to render the UI.
 */
sealed interface HomeUiState {

    val isLoading: Boolean
    val errorMessages: List<ErrorMessage>
    val searchInput: String

    /**
     * There are no posts to render.
     *
     * This could either be because they are still loading or they failed to load, and we are
     * waiting to reload them.
     */
    data class NoPosts(override val isLoading: Boolean, override val errorMessages: List<ErrorMessage>, override val searchInput: String) :
        HomeUiState

    /**
     * There are posts to render, as contained in [postsFeed].
     *
     * There is guaranteed to be a [selectedPost], which is one of the posts from [postsFeed].
     */
    data class HasPosts(
        val postsFeed: PostsFeed,
        val selectedPost: Post,
        val isArticleOpen: Boolean,
        val favorites: Set<String>,
        override val isLoading: Boolean,
        override val errorMessages: List<ErrorMessage>,
        override val searchInput: String,
    ) : HomeUiState
}

/**
 * An internal representation of the Home route state, in a raw form
 */
private data class HomeViewModelState(
    val postsFeed: PostsFeed? = null,
    val selectedPostId: String? = null, // TODO back selectedPostId in a SavedStateHandle
    val isArticleOpen: Boolean = false,
    val favorites: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val errorMessages: List<ErrorMessage> = emptyList(),
    val searchInput: String = "",
) {

    /**
     * Converts this [HomeViewModelState] into a more strongly typed [HomeUiState] for driving
     * the ui.
     */
    fun toUiState(): HomeUiState = if (postsFeed == null || postsFeed.allPosts.isEmpty()) {
        HomeUiState.NoPosts(
            isLoading = isLoading,
            errorMessages = errorMessages,
            searchInput = searchInput,
        )
    } else {
        HomeUiState.HasPosts(
            postsFeed = postsFeed,
            // Determine the selected post. This will be the post the user last selected.
            // If there is none (or that post isn't in the current feed), default to the
            // highlighted post
            selectedPost = postsFeed.allPosts.find {
                it.id == selectedPostId
            } ?: postsFeed.highlightedPost ?: postsFeed.recommendedPosts.firstOrNull() ?: postsFeed.allPosts.first(),
            isArticleOpen = isArticleOpen,
            favorites = favorites,
            isLoading = isLoading,
            errorMessages = errorMessages,
            searchInput = searchInput,
        )
    }
}

/**
 * ViewModel that handles the business logic of the Home screen
 */
class HomeViewModel(private val postsRepository: PostsRepository, preSelectedPostId: String?) : ViewModel() {

    private var searchJob: Job? = null
    private val TAG = "HomeViewModel"

    private val viewModelState = MutableStateFlow(
        HomeViewModelState(
            isLoading = true,
            selectedPostId = preSelectedPostId,
            isArticleOpen = preSelectedPostId != null,
        ),
    )

    // UI state exposed to the UI
    val uiState = viewModelState
        .map(HomeViewModelState::toUiState)
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            viewModelState.value.toUiState(),
        )

    init {
        refreshPosts()

        // Observe for favorite changes in the repo layer
        viewModelScope.launch {
            postsRepository.observeFavorites().collect { favorites ->
                viewModelState.update { it.copy(favorites = favorites) }
            }
        }
    }

    /**
     * Refresh posts and update the UI state accordingly
     */
    fun refreshPosts() {
        // Ui state is refreshing
        viewModelState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val result = postsRepository.getPostsFeed()
            viewModelState.update {
                when (result) {
                    is Result.Success -> it.copy(postsFeed = result.data, isLoading = false)
                    is Result.Error -> {
                        val errorMessages = it.errorMessages + ErrorMessage(
                            id = UUID.randomUUID().mostSignificantBits,
                            messageId = R.string.load_error,
                        )
                        it.copy(errorMessages = errorMessages, isLoading = false)
                    }
                }
            }
        }
    }

    /**
     * Toggle favorite of a post
     */
    fun toggleFavourite(postId: String) {
        viewModelScope.launch {
            postsRepository.toggleFavorite(postId)
        }
    }

    /**
     * Selects the given article to view more information about it.
     */
    fun selectArticle(postId: String) {
        // Treat selecting a detail as simply interacting with it
        interactedWithArticleDetails(postId)
    }

    /**
     * Notify that an error was displayed on the screen
     */
    fun errorShown(errorId: Long) {
        viewModelState.update { currentUiState ->
            val errorMessages = currentUiState.errorMessages.filterNot { it.id == errorId }
            currentUiState.copy(errorMessages = errorMessages)
        }
    }

    /**
     * Notify that the user interacted with the feed
     */
    fun interactedWithFeed() {
        viewModelState.update {
            it.copy(isArticleOpen = false)
        }
    }

    /**
     * Notify that the user interacted with the article details
     */
    fun interactedWithArticleDetails(postId: String) {
        viewModelState.update {
            it.copy(
                selectedPostId = postId,
                isArticleOpen = true,
            )
        }
    }

    /**
     * Notify that the user updated the search query
     */
    fun onSearchInputChanged(searchInput: String) {
        Log.d(TAG, "Search input changed to: '$searchInput'")

        viewModelState.update {
            it.copy(searchInput = searchInput)
        }

        // Cancel previous search job
        searchJob?.cancel()

        // Perform search when input changes with debounce
        if (searchInput.isBlank()) {
            Log.d(TAG, "Search input is blank, refreshing all posts")
            refreshPosts()
        } else {
            // Debounce search by 300ms
            searchJob = viewModelScope.launch {
                delay(300)
                Log.d(TAG, "Executing search for: '$searchInput'")
                viewModelState.update { it.copy(isLoading = true) }

                val result = postsRepository.searchPosts(searchInput)
                Log.d(TAG, "Search result: ${if (result is Result.Success) "${result.data.size} posts found" else "Error"}")

                viewModelState.update { currentState ->
                    when (result) {
                        is Result.Success -> {
                            val posts = result.data
                            val feed = if (posts.isEmpty()) {
                                Log.d(TAG, "No posts found for query '$searchInput'")
                                null
                            } else {
                                Log.d(TAG, "Creating feed with ${posts.size} posts")
                                PostsFeed(
                                    highlightedPost = posts.firstOrNull(),
                                    recommendedPosts = posts.take(5),
                                    popularPosts = posts.drop(5).take(5),
                                    recentPosts = posts.drop(10)
                                )
                            }
                            currentState.copy(postsFeed = feed, isLoading = false)
                        }
                        is Result.Error -> {
                            Log.e(TAG, "Error searching posts", result.exception)
                            val errorMessages = currentState.errorMessages + ErrorMessage(
                                id = UUID.randomUUID().mostSignificantBits,
                                messageId = R.string.load_error,
                            )
                            currentState.copy(errorMessages = errorMessages, isLoading = false)
                        }
                    }
                }
            }
        }
    }

    /**
     * Factory for HomeViewModel that takes PostsRepository as a dependency
     */
    companion object {
        fun provideFactory(postsRepository: PostsRepository, preSelectedPostId: String? = null): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(postsRepository, preSelectedPostId) as T
                }
            }
    }
}
