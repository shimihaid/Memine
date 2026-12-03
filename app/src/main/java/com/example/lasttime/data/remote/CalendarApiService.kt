package com.example.lasttime.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.serialization.Serializable

/**
 * 🐥 O Envelope de Dados do Feriado (DTO)!
 * É a caixinha em que a API na internet coloca as informações do feriado (data e nome)
 * para mandar de viagem pela rede até o celular.
 */
@Serializable
data class HolidayDto(
    val date: String,
    val localName: String,
    val name: String
)

/**
 * 🐥 O Carteiro de Internet (CalendarApiService)!
 * Usa o Ktor Client para viajar até o site público (https://date.nager.at)
 * e buscar a lista com todos os feriados nacionais do Brasil!
 */
class CalendarApiService(private val client: HttpClient) {

    // Vai até a internet buscar a lista de feriados do Brasil para o ano solicitado
    suspend fun getPublicHolidays(year: Int, countryCode: String = "BR"): List<HolidayDto> =
        client.get("https://date.nager.at/api/v3/PublicHolidays/$year/$countryCode").body()
}
