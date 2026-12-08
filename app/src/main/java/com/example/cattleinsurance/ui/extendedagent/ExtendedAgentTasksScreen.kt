package com.example.cattleinsurance.ui.extendedagent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cattleinsurance.R

@Composable
fun ExtendedAgentTasksScreen(
    tasks: List<ExtendedAgentTaskModel> = emptyList(),
    initialFilter: TaskStatus = TaskStatus.ALL,
    onNavigateToHome: () -> Unit = {},
    onNavigateToTaskDetail: (String) -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    var selectedFilter by remember { mutableStateOf(initialFilter) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredTasks = remember(tasks, selectedFilter, searchQuery) {
        tasks.filter { task ->
            when (selectedFilter) {
                TaskStatus.ALL -> true
                else -> task.status == selectedFilter
            }
        }.filter { task ->
            if (searchQuery.isBlank()) true
            else {
                task.id.contains(searchQuery, ignoreCase = true) ||
                        task.farmerName.contains(searchQuery, ignoreCase = true) ||
                        task.title.contains(searchQuery, ignoreCase = true) ||
                        task.location.contains(searchQuery, ignoreCase = true) ||
                        task.village.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Scaffold(
        containerColor = CreamBackground,
        bottomBar = {
            ExtendedAgentBottomNavBar(
                selectedTab = "TASKS",
                onSelectHome = onNavigateToHome,
                onSelectTasks = { /* Already on Tasks */ },
                onSelectProfile = onNavigateToProfile
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Screen Title: My Tasks
            Text(
                text = "My Tasks",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkNavyText,
                modifier = Modifier.padding(bottom = 14.dp)
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search farmer, village or application ID",
                        fontSize = 13.sp,
                        color = TaupeLabel
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = TaupeLabel,
                        modifier = Modifier.size(20.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedBorderColor = RustOrange,
                    unfocusedBorderColor = CardBorderColor
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Filter Chips Row
            FilterPillRow(
                selectedStatus = selectedFilter,
                onSelectStatus = { selectedFilter = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Section Subtitle
            Text(
                text = "Selected task",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = HeaderBrown,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Task Cards List via LazyColumn
            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No tasks found",
                        fontSize = 15.sp,
                        color = TaupeLabel
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        TaskCardItem(
                            task = task,
                            onClick = { onNavigateToTaskDetail(task.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterPillRow(
    selectedStatus: TaskStatus,
    onSelectStatus: (TaskStatus) -> Unit
) {
    val filters = listOf(
        TaskStatus.ALL to "All",
        TaskStatus.COMPLETED to "completed",
        TaskStatus.IN_PROGRESS to "In progress",
        TaskStatus.ASSIGNED to "Assigned"
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(filters) { (status, label) ->
            val isSelected = selectedStatus == status

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) RustOrange else SurfaceWhite)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) RustOrange else TaupeLabel,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onSelectStatus(status) }
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else HeaderBrown
                )
            }
        }
    }
}

@Composable
fun TaskCardItem(
    task: ExtendedAgentTaskModel,
    onClick: () -> Unit
) {
    val badgeBg = when (task.status) {
        TaskStatus.COMPLETED -> CompletedGreenBg
        TaskStatus.IN_PROGRESS -> LightPeach
        TaskStatus.ASSIGNED -> LightPeach
        TaskStatus.ALL -> LightPeach
    }

    val badgeTextColor = when (task.status) {
        TaskStatus.COMPLETED -> CompletedGreenText
        TaskStatus.IN_PROGRESS -> RustOrange
        TaskStatus.ASSIGNED -> RustOrange
        TaskStatus.ALL -> RustOrange
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, CardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top Row: Unique App ID & Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.id,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkNavyText
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = task.badgeText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = badgeTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Task Title
            Text(
                text = task.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = DarkNavyText
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Schedule Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Schedule",
                    fontSize = 13.sp,
                    color = TaupeLabel
                )
                Text(
                    text = task.scheduleTime,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkNavyText
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Distance Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Distance",
                    fontSize = 13.sp,
                    color = TaupeLabel
                )
                Text(
                    text = task.distanceText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkNavyText
                )
            }
        }
    }
}

@Composable
fun ExtendedAgentBottomNavBar(
    selectedTab: String,
    onSelectHome: () -> Unit,
    onSelectTasks: () -> Unit,
    onSelectProfile: () -> Unit
) {
    NavigationBar(
        containerColor = SurfaceWhite,
        tonalElevation = 6.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == "HOME",
            onClick = onSelectHome,
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home", fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AssignedBlue,
                selectedTextColor = AssignedBlue,
                indicatorColor = AssignedBlue.copy(alpha = 0.1f),
                unselectedIconColor = TaupeLabel,
                unselectedTextColor = TaupeLabel
            )
        )
        NavigationBarItem(
            selected = selectedTab == "TASKS",
            onClick = onSelectTasks,
            icon = { Icon(painter = painterResource(id = R.drawable.ic_nav_tasks_bag), contentDescription = "Tasks", modifier = Modifier.size(22.dp)) },
            label = { Text("Tasks", fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AssignedBlue,
                selectedTextColor = AssignedBlue,
                indicatorColor = AssignedBlue.copy(alpha = 0.1f),
                unselectedIconColor = TaupeLabel,
                unselectedTextColor = TaupeLabel
            )
        )
        NavigationBarItem(
            selected = selectedTab == "PROFILE",
            onClick = onSelectProfile,
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile", fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AssignedBlue,
                selectedTextColor = AssignedBlue,
                indicatorColor = AssignedBlue.copy(alpha = 0.1f),
                unselectedIconColor = TaupeLabel,
                unselectedTextColor = TaupeLabel
            )
        )
    }
}
