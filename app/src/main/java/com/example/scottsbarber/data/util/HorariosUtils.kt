package com.example.scottsbarber.data.util

import com.example.scottsbarber.data.model.Agendamento
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

object HorarioUtils {
    val TODOS_SLOTS = listOf(
        "08:00", "08:30", "09:00", "09:30", "10:00", "10:30",
        "11:00", "11:30", "12:00", "12:30", "13:00", "13:30",
        "14:00", "14:30", "15:00", "15:30", "16:00", "16:30",
        "17:00", "17:30"
    )

    fun calcularHorariosDisponiveis(
        dataSelecionada: String,
        agendamentosDoDia: List<Agendamento>,
        slotsNecessarios: Int,
        ignorarAgendamentoId: String? = null
    ): List<String> {
        val hoje = LocalDate.now()
        val dataEscolhida = try {
            LocalDate.parse(dataSelecionada)
        } catch (e: Exception) {
            return emptyList()
        }

        if (dataEscolhida.isBefore(hoje)) {
            return emptyList()
        }

        val ehHoje = dataEscolhida.isEqual(hoje)
        val agora = LocalTime.now()
        val formatter = DateTimeFormatter.ofPattern("HH:mm")

        val slotsOcupados = mutableSetOf<String>()

        agendamentosDoDia
            .filter { it.status == "ativo" && it.id != ignorarAgendamentoId }
            .forEach { ag ->
                val index = TODOS_SLOTS.indexOf(ag.horarioInicio)
                if (index != -1) {
                    slotsOcupados.add(TODOS_SLOTS[index])
                    if (ag.slotsOcupados == 2 && index + 1 < TODOS_SLOTS.size) {
                        slotsOcupados.add(TODOS_SLOTS[index + 1])
                    }
                }
            }

        return TODOS_SLOTS.filterIndexed { index, slot ->
            val horaSlot = LocalTime.parse(slot, formatter)
            val horarioJaPassou = ehHoje && !horaSlot.isAfter(agora)

            if (horarioJaPassou) {
                false
            } else if (slotsNecessarios == 1) {
                !slotsOcupados.contains(slot)
            } else {
                val proximoIndex = index + 1
                proximoIndex < TODOS_SLOTS.size &&
                        !slotsOcupados.contains(slot) &&
                        !slotsOcupados.contains(TODOS_SLOTS[proximoIndex])
            }
        }
    }

    fun formatarDataBr(dataIso: String): String {
        return try {
            val date = LocalDate.parse(dataIso)
            date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        } catch (e: Exception) {
            dataIso
        }
    }
}