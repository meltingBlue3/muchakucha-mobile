package com.muchakucha.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 日期时间选择器字段组件
 * 先选择日期，再选择时间
 * 
 * @param value 当前选中的日期时间，null 表示未选择
 * @param onValueChange 日期时间改变回调
 * @param label 标签文本
 * @param modifier 修饰符
 * @param placeholder 占位符文本
 * @param enabled 是否启用
 * @param isError 是否显示错误状态
 * @param required 是否必填（用于标签显示）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerField(
    value: LocalDateTime?,
    onValueChange: (LocalDateTime?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "选择日期和时间",
    enabled: Boolean = true,
    isError: Boolean = false,
    required: Boolean = false
) {
    var showDateDialog by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }
    var tempDate by remember { mutableStateOf<LocalDate?>(null) }
    
    // 格式化日期时间显示
    val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy年M月d日 HH:mm")
    val displayText = value?.format(dateTimeFormatter) ?: ""
    
    // 只读的文本框，点击时打开日期选择器
    OutlinedTextField(
        value = displayText,
        onValueChange = { },
        label = { Text(if (required) "$label *" else label) },
        placeholder = { Text(placeholder) },
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { showDateDialog = true },
        enabled = false, // 禁用输入，但保持样式
        readOnly = true,
        isError = isError,
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = "选择日期和时间",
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
    if (showDateDialog) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = value?.toLocalDate()?.let {
                it.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            }
        )
        
        DatePickerDialog(
            onDismissRequest = { showDateDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            tempDate = selectedDate
                            showDateDialog = false
                            showTimeDialog = true
                        }
                    }
                ) {
                    Text("下一步")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onValueChange(null)
                        showDateDialog = false
                    }
                ) {
                    Text("清除")
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = true
            )
        }
    }
    
    // 时间选择对话框
    if (showTimeDialog) {
        val currentTime = value?.toLocalTime() ?: LocalTime.of(12, 0)
        val timePickerState = rememberTimePickerState(
            initialHour = currentTime.hour,
            initialMinute = currentTime.minute,
            is24Hour = true
        )
        
        AlertDialog(
            onDismissRequest = {
                showTimeDialog = false
                tempDate = null
            },
            title = { Text("选择时间") },
            text = {
                Column {
                    TimePicker(
                        state = timePickerState,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedTime = LocalTime.of(
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        val selectedDate = tempDate ?: value?.toLocalDate() ?: LocalDate.now()
                        onValueChange(LocalDateTime.of(selectedDate, selectedTime))
                        showTimeDialog = false
                        tempDate = null
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showTimeDialog = false
                        tempDate = null
                    }
                ) {
                    Text("取消")
                }
            }
        )
    }
}

