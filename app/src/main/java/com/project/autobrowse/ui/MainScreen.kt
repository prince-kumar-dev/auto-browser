package com.project.autobrowse.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.project.autobrowse.util.JsScripts
import com.project.autobrowse.viewmodel.WebViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val viewModel: WebViewModel = viewModel()

    val tabs = listOf(
        TabItem("Google", Icons.Default.Search, "https://www.google.com", JsScripts.googleSearch),
        TabItem(
            "GeeksforGeeks",
            Icons.Default.Code,
            "https://auth.geeksforgeeks.org",
            JsScripts.gfgLogin
        ),
        TabItem(
            "W3Schools",
            Icons.Default.School,
            "https://www.w3schools.com/html/html_forms.asp",
            JsScripts.w3schoolsForm
        )
    )

    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            "AutoBrowse",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    indicator = { tabPositions ->
                        if (tabPositions.isNotEmpty() && selectedTab < tabPositions.size) {
                            TabRowDefaults.Indicator(
                                Modifier
                                    .tabIndicatorOffset(tabPositions[selectedTab])
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                ) {
                    tabs.forEachIndexed { index, tab ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(tab.title) },
                            icon = { Icon(tab.icon, contentDescription = tab.title) }
                        )
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            WebTabContainer(
                tabs = tabs,
                selectedTab = selectedTab,
                viewModel = viewModel
            )
        }
    }
}

data class TabItem(
    val title: String,
    val icon: ImageVector,
    val url: String,
    val jsScript: String
)