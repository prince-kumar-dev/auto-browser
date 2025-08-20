package com.project.autobrowse.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.project.autobrowse.data.CookieStorage
import com.project.autobrowse.viewmodel.WebViewModel

@Composable
fun WebTabContainer(
    tabs: List<TabItem>,
    selectedTab: Int,
    viewModel: WebViewModel
) {
    val context = LocalContext.current

    // Create WebViews for all tabs but only show the selected one
    tabs.forEachIndexed { index, tab ->
        key(index) {
            if (index == selectedTab) {
                WebTab(
                    url = tab.url,
                    jsAction = tab.jsScript,
                    tabIndex = index,
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    // Handle cookie restoration when tab changes
    LaunchedEffect(selectedTab) {
        if (selectedTab < tabs.size) {
            CookieStorage.restoreCookies(context, tabs[selectedTab].url)
        }
    }

    // Save cookies when the composable is disposed
    DisposableEffect(Unit) {
        onDispose {
            tabs.forEachIndexed { index, tab ->
                CookieStorage.saveCookies(context, tab.url)
            }
        }
    }
}