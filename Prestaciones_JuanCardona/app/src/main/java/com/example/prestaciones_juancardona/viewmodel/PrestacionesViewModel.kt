package com.example.prestaciones_juancardona.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.prestaciones_juancardona.model.PrestacionesResult
import kotlin.math.round

class PrestacionesViewModel : ViewModel() {

    var salario by mutableStateOf("")               // texto salario mensual
        private set

    var diasTrabajados by mutableStateOf("")        // texto dias trabajados
        private set

    var tieneAuxilioTransporte by mutableStateOf(false) // switch/checkbox
        private set

    var resultado by mutableStateOf(PrestacionesResult())
        private set

    var mostrarError by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf("")
        private set


    var auxilioAplicado by mutableStateOf(false)
        private set

    companion object {
        const val SALARIO_MINIMO = 1_300_000.0
        const val AUXILIO_TRANSPORTE = 162_000.0
        const val DIAS_ANIO = 360.0
    }

    fun onSalarioChange(nuevo: String) {
        salario = nuevo
    }

    fun onDiasChange(nuevo: String) {
        diasTrabajados = nuevo
    }

    fun onTieneAuxilioChange(nuevo: Boolean) {
        tieneAuxilioTransporte = nuevo
    }

    fun calcularPrestaciones() {

        mostrarError = false
        mensajeError = ""
        resultado = PrestacionesResult()
        auxilioAplicado = false


        if (salario.isBlank()) {
            mostrarError = true
            mensajeError = "Ingrese el salario mensual."
            return
        }
        if (diasTrabajados.isBlank()) {
            mostrarError = true
            mensajeError = "Ingrese los días trabajados."
            return
        }

        val salarioNum = salario.replace(",", ".").toDoubleOrNull()
        val diasNum = diasTrabajados.replace(",", ".").toDoubleOrNull()

        if (salarioNum == null || salarioNum <= 0.0) {
            mostrarError = true
            mensajeError = "Salario inválido. Ingrese un número mayor que 0."
            return
        }
        if (diasNum == null || diasNum <= 0.0 || diasNum > DIAS_ANIO) {
            mostrarError = true
            mensajeError = "Días inválidos. Ingrese un valor entre 1 y ${DIAS_ANIO.toInt()}."
            return
        }


        val aplicaPorSalario = salarioNum <= 2 * SALARIO_MINIMO
        auxilioAplicado = aplicaPorSalario && tieneAuxilioTransporte


        val primaRaw = (salarioNum * diasNum) / DIAS_ANIO


        val baseCesantias = if (auxilioAplicado) salarioNum + AUXILIO_TRANSPORTE else salarioNum
        val cesantiasRaw = (baseCesantias * diasNum) / DIAS_ANIO


        val interesesRaw = (cesantiasRaw * diasNum * 0.12) / DIAS_ANIO


        val vacacionesRaw = (salarioNum * diasNum) / (DIAS_ANIO * 2.0)


        val totalRaw = primaRaw + cesantiasRaw + interesesRaw + vacacionesRaw

        fun round2(v: Double) = (round(v * 100) / 100.0)

        resultado = PrestacionesResult(
            prima = round2(primaRaw),
            cesantias = round2(cesantiasRaw),
            interesesCesantias = round2(interesesRaw),
            vacaciones = round2(vacacionesRaw),
            total = round2(totalRaw)
        )


        if (tieneAuxilioTransporte && !aplicaPorSalario) {
            mostrarError = true
            mensajeError = "El auxilio de transporte no aplica porque el salario supera 2 × SMLMV."
        }
    }

    fun limpiarCampos() {
        salario = ""
        diasTrabajados = ""
        tieneAuxilioTransporte = false
        resultado = PrestacionesResult()
        mostrarError = false
        mensajeError = ""
        auxilioAplicado = false
    }
}

