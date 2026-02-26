package com.example.alcometer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alcometer.ui.theme.AlcometerTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlcometerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AlcometerApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AlcometerApp(modifier: Modifier = Modifier) {
    var weightInput by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var bottles by remember { mutableIntStateOf(0) }
    var hours by remember { mutableIntStateOf(0) }
    var result by remember { mutableDoubleStateOf(0.0) }

    val bottlesList = (0..20).toList()
    val hoursList = (1..24).toList() // Usually at least 1 hour is selected as per image

    // Custom colors to match the image
    val primaryPurple = Color(0xFF6200EE) // Classic Material purple
    val resultTeal = Color(0xFF03DAC5)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Alcometer",
            fontSize = 32.sp,
            fontWeight = FontWeight.Normal,
            color = primaryPurple,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 16.dp)
        )

        OutlinedTextField(
            value = weightInput,
            onValueChange = { weightInput = it },
            label = { Text("Enter weight") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        Column(Modifier.selectableGroup()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (gender == "Male"),
                        onClick = { gender = "Male" },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (gender == "Male"),
                    onClick = null,
                    colors = RadioButtonDefaults.colors(selectedColor = resultTeal)
                )
                Text("Male", modifier = Modifier.padding(start = 8.dp))
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (gender == "Female"),
                        onClick = { gender = "Female" },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (gender == "Female"),
                    onClick = null,
                    colors = RadioButtonDefaults.colors(selectedColor = resultTeal)
                )
                Text("Female", modifier = Modifier.padding(start = 8.dp))
            }
        }

        DropdownSelector(
            label = "Select bottles",
            options = bottlesList,
            selectedOption = bottles,
            onOptionSelected = { bottles = it }
        )

        DropdownSelector(
            label = "Select hours",
            options = hoursList,
            selectedOption = if (hours == 0) 1 else hours, // Default to 1 as per image
            onOptionSelected = { hours = it }
        )

        Text(
            text = String.format(Locale.getDefault(), "%.2f", result),
            fontSize = 24.sp,
            color = resultTeal,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Button(
            onClick = {
                val weight = weightInput.toDoubleOrNull() ?: 0.0
                if (weight > 0) {
                    val selectedHours = if (hours == 0) 1 else hours
                    val litres = bottles * 0.33
                    val grams = litres * 8 * 4.5
                    val burning = weight / 10
                    val gramsLeft = grams - (burning * selectedHours)
                    val factor = if (gender == "Male") 0.7 else 0.6
                    val calculatedResult = if (gramsLeft > 0) gramsLeft / (weight * factor) else 0.0
                    result = calculatedResult
                } else {
                    result = 0.0
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = primaryPurple),
            shape = MaterialTheme.shapes.extraSmall // Rectangular like in the image
        ) {
            Text("CALCULATE", color = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    label: String,
    options: List<Int>,
    selectedOption: Int,
    onOptionSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedOption.toString(),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.toString()) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}
