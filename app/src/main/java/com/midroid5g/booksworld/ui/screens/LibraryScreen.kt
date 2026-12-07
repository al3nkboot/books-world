package com.midroid5g.booksworld.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.ui.AppViewModel
import com.midroid5g.booksworld.ui.components.EmptyState

@Composable
fun LibraryScreen(viewModel: AppViewModel) {
    EmptyState(
        title = stringResource(R.string.library_empty_title),
        body = stringResource(R.string.library_empty_body),
        modifier = Modifier.fillMaxSize(),
    )
}
