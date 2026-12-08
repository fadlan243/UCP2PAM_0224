package com.example.ternakku.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItemDefaults.contentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.ui.theme.FieldBlue
import com.example.ternakku.ui.theme.Green
import com.example.ternakku.ui.theme.Red
import com.example.ternakku.ui.theme.TextSub
import com.example.ternakku.ui.theme.neuInset
import com.example.ternakku.ui.theme.neuRaised

/** "budi santoso" -> "BS", "budi_santoso" -> "BS", "budi" -> "BU" */
fun initialsOf(name: String?): String {
    val parts = name.orEmpty().trim().split(Regex("[\\s_.\\-]+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts.first()[0]}${parts.last()[0]}".uppercase()
    }
}

@Composable
fun InitialAvatar(name: String?, size: Dp = 56.dp, modifier: Modifier = Modifier) {
    val initials = initialsOf(name)
    Box(
        modifier = modifier
            .size(size)
            .neuRaised(radius = size / 2)
            .semantics { contentDescription = "Foto profil $initials" },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Green,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.36f).sp
        )
    }
}

@Composable
fun NeuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Green,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val fill = if (enabled) color else color.copy(alpha = 0.55f)
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = contentColor,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = contentColor
        ),
        elevation = null,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .neuRaised(radius = 18.dp, offset = 6.dp, blur = 12.dp, fill = fill)
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = Color.White)
        } else {
            Text(text, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun NeuTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSub)
        }
        TextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            enabled = enabled,
            readOnly = readOnly,
            isError = error != null,
            placeholder = placeholder?.let { { Text(it) } },
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .neuInset(fill = FieldBlue, isError = error != null)
        )
        if (error != null) {
            Text(error, fontSize = 12.sp, color = Red)
        }
    }
}