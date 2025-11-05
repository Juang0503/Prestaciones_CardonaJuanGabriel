package com.example.prestaciones_juancardona.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prestaciones_juancardona.viewmodel.PrestacionesViewModel
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.ui.tooling.preview.Preview
import com.example.prestaciones_juancardona.viewmodel.PrestacionesViewModel as PreviewVM
import com.example.prestaciones_juancardona.ui.theme.Prestaciones_JuanCardonaTheme

@Composable
fun PrestacionesScreen(viewModel: PrestacionesViewModel) {
    val salario = viewModel.salario
    val dias = viewModel.diasTrabajados
    val tieneAuxilio = viewModel.tieneAuxilioTransporte
    val resultado = viewModel.resultado
    val mostrarError = viewModel.mostrarError
    val mensajeError = viewModel.mensajeError
    val auxilioAplicado = viewModel.auxilioAplicado

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("es", "CO"))
    }
    fun formatCurrency(value: Double): String = currencyFormatter.format(value)

    Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Calculadora de Prestaciones Sociales",
                fontSize = 22.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = salario,
                onValueChange = { viewModel.onSalarioChange(it) },
                label = { Text("Salario Mensual ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = dias,
                onValueChange = { viewModel.onDiasChange(it) },
                label = { Text("Días trabajados (máx 360)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Recibe auxilio de transporte", modifier = Modifier.weight(1f))
                Switch(
                    checked = tieneAuxilio,
                    onCheckedChange = { viewModel.onTieneAuxilioChange(it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(modifier = Modifier.weight(1f), onClick = { viewModel.calcularPrestaciones() }) {
                    Text("Calcular")
                }
                OutlinedButton(modifier = Modifier.weight(1f), onClick = { viewModel.limpiarCampos() }) {
                    Text("Limpiar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (mostrarError && mensajeError.isNotEmpty()) {
                Text(
                    text = mensajeError,
                    color = Color.Red,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (resultado.total > 0.0) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        ResultRow("Prima de Servicios:", formatCurrency(resultado.prima))
                        Spacer(modifier = Modifier.height(6.dp))
                        ResultRow("Cesantías:", formatCurrency(resultado.cesantias))
                        Spacer(modifier = Modifier.height(6.dp))
                        ResultRow("Intereses s/Cesantías:", formatCurrency(resultado.interesesCesantias))
                        Spacer(modifier = Modifier.height(6.dp))
                        ResultRow("Vacaciones:", formatCurrency(resultado.vacaciones))

                        Spacer(modifier = Modifier.height(12.dp))

                        Divider()

                        Spacer(modifier = Modifier.height(12.dp))


                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFDCEFFF))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "TOTAL PRESTACIONES", fontSize = 16.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = formatCurrency(resultado.total), fontSize = 20.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))


                        val infoAuxilio = if (auxilioAplicado) {
                            "Auxilio de transporte aplicado."
                        } else {
                            "Auxilio de transporte no aplicado."
                        }
                        Text(text = infoAuxilio, fontSize = 12.sp, color = Color.DarkGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, fontSize = 16.sp)
        Text(text = value, fontSize = 16.sp)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewPrestacionesScreen() {
    Prestaciones_JuanCardonaTheme {
        val previewVm = PreviewVM()
        previewVm.onSalarioChange("1300000")
        previewVm.onDiasChange("360")
        previewVm.onTieneAuxilioChange(true)
        previewVm.calcularPrestaciones()
        PrestacionesScreen(viewModel = previewVm)
    }
}

