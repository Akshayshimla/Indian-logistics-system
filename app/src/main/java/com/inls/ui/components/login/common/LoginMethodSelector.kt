package com.inls.ui.components.login.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.MaterialTheme
import com.inls.ui.screens.global.LoginMethod
import com.inls.ui.theme.INLSTheme

/**
 * A composable function that displays a segmented control for selecting between login methods.
 *
 * @param selectedMethod The currently selected login method
 * @param onMethodSelected Callback when a login method is selected
 * @param modifier Modifier to be applied to the component
 * @param cornerRadius Corner radius of the segmented control and its segments
 * @param selectedColor Background color of the selected segment
 * @param unselectedColor Background color of the unselected segments and container
 * @param selectedTextColor Text color of the selected segment
 * @param unselectedTextColor Text color of the unselected segments
 */
@Composable
fun LoginMethodSelector(
    selectedMethod: LoginMethod,
    onMethodSelected: (LoginMethod) -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    unselectedColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
    selectedTextColor: Color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 1f),
    unselectedTextColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
) {
    SegmentedTextControl(
        items = LoginMethod.entries.map { it.title },
        selectedItem = selectedMethod.title,
        onItemSelected = { selectedTitle ->
            onMethodSelected(LoginMethod.entries.first { it.title == selectedTitle })
        },
        modifier = modifier,
        cornerRadius = cornerRadius,
        selectedColor = selectedColor,
        unselectedColor = unselectedColor,
        selectedTextColor = selectedTextColor,
        unselectedTextColor = unselectedTextColor
    )
}

/**
 * Preview of the [LoginMethodSelector] component with [LoginMethod.EMAIL] selected.
 *
 * This preview is designed to mimic the look of the component when it is rendered in the app.
 * By using [INLSTheme] and [MaterialTheme], we ensure that the component is styled correctly.
 */
@Preview(showBackground = true)
@Composable
fun LoginMethodSelectorEmailPreview() {
    INLSTheme {
        LoginMethodSelector(
            selectedMethod = LoginMethod.EMAIL,
            onMethodSelected = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Preview of the LoginMethodSelector component with Phone selected.
 *
 * This preview is designed to mimic the look of the component when it is rendered in the app.
 * By using [INLSTheme] and [MaterialTheme], we ensure that the component is styled correctly.
 *
 * The [selectedMethod] is set to [LoginMethod.PHONE] to demonstrate how the component looks when
 * the phone login method is selected.
 *
 * The [onMethodSelected] callback is empty because we are not interested in testing the behavior
 * of the component when the selection changes.
 *
 * The [modifier] is set to [Modifier.fillMaxWidth] to cause the component to occupy the full
 * width of the screen.
 *
 * This preview is useful for verifying that the component renders as expected and for testing
 * the look of the component with different theme settings.
 */
@Preview(showBackground = true)
@Composable
fun LoginMethodSelectorPhonePreview() {
    INLSTheme {
        LoginMethodSelector(
            selectedMethod = LoginMethod.PHONE,
            onMethodSelected = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}