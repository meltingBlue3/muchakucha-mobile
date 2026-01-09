package com.muchakucha.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 日期选择器字段组件
 * 
 * @param value 当前选中的日期，null 表示未选择
 * @param onValueChange 日期改变回调
 * @param label 标签文本
 * @param modifier 修饰符
 * @param placeholder 占位符文本
 * @param enabled 是否启用
 * @param isError 是否显示错误状态
 * @param required 是否必填（用于标签显示）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    value: LocalDate?,
    onValueChange: (LocalDate?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "选择日期",
    enabled: Boolean = true,
    isError: Boolean = false,
    required: Boolean = false
) {
    var showDialog by remember { mutableStateOf(false) }
    
    // 格式化日期显示
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy年M月d日")
    val displayText = value?.format(dateFormatter) ?: ""
    
    // 只读的文本框，点击时打开日期选择器
    OutlinedTextField(
        value = displayText,
        onValueChange = { },
        label = { Text(if (required) "$label *" else label) },
        placeholder = { Text(placeholder) },
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { showDialog = true },
        enabled = false, // 禁用输入，但保持样式
        readOnly = true,
        isError = isError,
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = "选择日期",
                tint = if (enabled) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                }
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            disabledTextColor = MaterialTheme.colorScheme.onSurface,
            disabledBorderColor = if (isError) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.outline
            },
            disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledLabelColor = if (isError) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
    
    // 日期选择对话框
    if (showDialog) {
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onValueChange(null)
                    showDialog = false
                }) {
                    Text("清除")
                }
            }
        ) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = value?.let {
                    it.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                }
            )
            
            DatePicker(
                state = datePickerState,
                showModeToggle = true
            )
            
            // 当用户选择日期时更新值
            LaunchedEffect(datePickerState.selectedDateMillis) {
                datePickerState.selectedDateMillis?.let { millis ->
                    val selectedDate = Instant.ofEpochMilli(millis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                    onValueChange(selectedDate)
                }
            }
        }
    }
}

