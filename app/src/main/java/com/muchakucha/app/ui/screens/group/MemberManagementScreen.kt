package com.muchakucha.app.ui.screens.group

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.muchakucha.app.domain.model.GroupMemberDetail
import com.muchakucha.app.domain.model.GroupRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberManagementScreen(
    groupId: Int,
    onNavigateBack: () -> Unit,
    viewModel: MemberManagementViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val canManageMembers = viewModel.canManageMembers()
    
    LaunchedEffect(groupId) {
        viewModel.loadMembers(groupId)
    }

    // 添加成员对话框
    if (uiState.showAddDialog) {
        AddMemberDialog(
            email = uiState.email,
            selectedRole = uiState.selectedRole,
            isLoading = uiState.isLoading,
            onEmailChange = viewModel::onEmailChange,
            onRoleChange = viewModel::onRoleChange,
            onDismiss = { viewModel.hideAddMemberDialog() },
            onConfirm = { viewModel.addMember() }
        )
    }

    // 编辑角色对话框
    if (uiState.showEditRoleDialog && uiState.selectedMember != null) {
        EditRoleDialog(
            member = uiState.selectedMember!!,
            selectedRole = uiState.selectedRole,
            isLoading = uiState.isLoading,
            onRoleChange = viewModel::onRoleChange,
            onDismiss = { viewModel.hideEditRoleDialog() },
            onConfirm = { viewModel.updateMemberRole() }
        )
    }

    // 删除成员确认对话框
    if (uiState.showDeleteMemberDialog && uiState.selectedMember != null) {
        AlertDialog(
            onDismissRequest = { viewModel.hideDeleteMemberDialog() },
            title = { Text("删除成员") },
            text = {
                Text("确定要从群组中移除 \"${uiState.selectedMember!!.userNickname}\" 吗？")
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.removeMember() },
                    enabled = !uiState.isLoading
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.hideDeleteMemberDialog() },
                    enabled = !uiState.isLoading
                ) {
                    Text("取消")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("成员管理") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (canManageMembers) {
                        IconButton(onClick = { viewModel.showAddMemberDialog() }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = "添加成员")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading && uiState.members.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.error != null && uiState.members.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = uiState.error!!,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadMembers(groupId) }) {
                            Text("重试")
                        }
                    }
                }
                uiState.members.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "暂无成员",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.members) { member ->
                            MemberItem(
                                member = member,
                                canEdit = viewModel.canEditMember(member),
                                canDelete = viewModel.canDeleteMember(member),
                                onEditClick = { viewModel.showEditRoleDialog(member) },
                                onDeleteClick = { viewModel.showDeleteMemberDialog(member) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MemberItem(
    member: GroupMemberDetail,
    canEdit: Boolean,
    canDelete: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.userNickname,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = member.userEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            RoleBadge(role = member.role)

            if (canEdit || canDelete) {
                Spacer(modifier = Modifier.width(8.dp))
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "更多操作"
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        if (canEdit) {
                            DropdownMenuItem(
                                text = { Text("编辑角色") },
                                onClick = {
                                    showMenu = false
                                    onEditClick()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Edit, contentDescription = null)
                                }
                            )
                        }
                        if (canDelete) {
                            DropdownMenuItem(
                                text = { Text("删除成员") },
                                onClick = {
                                    showMenu = false
                                    onDeleteClick()
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoleBadge(role: GroupRole) {
    val (text, color) = when (role) {
        GroupRole.OWNER -> "所有者" to MaterialTheme.colorScheme.primary
        GroupRole.ADMIN -> "管理员" to MaterialTheme.colorScheme.tertiary
        GroupRole.MEMBER -> "成员" to MaterialTheme.colorScheme.secondary
    }
    
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = color,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
fun AddMemberDialog(
    email: String,
    selectedRole: GroupRole,
    isLoading: Boolean,
    onEmailChange: (String) -> Unit,
    onRoleChange: (GroupRole) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text("添加成员") },
        text = {
            Column {
                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = { Text("邮箱地址") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "角色",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                GroupRole.entries.forEach { role ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedRole == role,
                            onClick = { onRoleChange(role) },
                            enabled = !isLoading
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (role) {
                                GroupRole.OWNER -> "所有者"
                                GroupRole.ADMIN -> "管理员"
                                GroupRole.MEMBER -> "成员"
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = !isLoading && email.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("添加")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text("取消")
            }
        }
    )
}

@Composable
fun EditRoleDialog(
    member: GroupMemberDetail,
    selectedRole: GroupRole,
    isLoading: Boolean,
    onRoleChange: (GroupRole) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text("编辑角色") },
        text = {
            Column {
                Text(
                    text = "${member.userNickname} (${member.userEmail})",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Text(
                    text = "选择角色",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                // 不能将角色设置为 OWNER
                listOf(GroupRole.ADMIN, GroupRole.MEMBER).forEach { role ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedRole == role,
                            onClick = { onRoleChange(role) },
                            enabled = !isLoading
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (role) {
                                GroupRole.ADMIN -> "管理员"
                                GroupRole.MEMBER -> "成员"
                                else -> ""
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = !isLoading && selectedRole != member.role
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("保存")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text("取消")
            }
        }
    )
}
