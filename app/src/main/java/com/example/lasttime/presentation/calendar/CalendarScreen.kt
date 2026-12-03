package com.example.lasttime.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lasttime.presentation.AppViewModelProvider
import com.example.lasttime.presentation.components.toBr
import com.example.lasttime.ui.theme.AppBackground
import com.example.lasttime.ui.theme.DarkText
import com.example.lasttime.ui.theme.GrayText
import com.example.lasttime.ui.theme.PrimaryNavy
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/**
 * 🐥 Tela do Calendário com Exibição de Feriados!
 * Exibe o calendário interativo onde os dias que são feriados são destacados com um ponto colorido.
 * Ao tocar em uma data, mostra os detalhes do feriado e o botão de adicionar atividade.
 */
@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    onDayClick: (LocalDate) -> Unit = {},
    onAddActivityForDate: (LocalDate) -> Unit = {},
    viewModel: CalendarViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    var currentYearMonth by remember { mutableStateOf(YearMonth.of(2026, 10)) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    // 🌊 Coleta os feriados do ano carregados pela CalendarViewModel
    val holidays by viewModel.holidays.collectAsStateWithLifecycle()

    // Atualiza os feriados sempre que o ano mudar no calendário
    LaunchedEffect(currentYearMonth.year) {
        viewModel.loadHolidaysForYear(currentYearMonth.year)
    }

    // Mapeia os feriados por data para busca rápida
    val holidaysByDate = remember(holidays) { holidays.associateBy { it.date } }

    // Lista de feriados pertencentes ao mês exibido
    val monthHolidays = remember(holidays, currentYearMonth) {
        holidays.filter { YearMonth.from(it.date) == currentYearMonth }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(top = 16.dp, start = 12.dp, end = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 📅 CARD DO CALENDÁRIO COM GRID DE DIAS E FERIADOS
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Header: - Mês Ano +
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "–",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText,
                            modifier = Modifier
                                .clickable {
                                    currentYearMonth = currentYearMonth.minusMonths(1)
                                }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )

                        val monthName = currentYearMonth.month.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("pt-BR"))
                            .replaceFirstChar { it.uppercase() }
                        Text(
                            text = "$monthName ${currentYearMonth.year}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText,
                            fontFamily = FontFamily.Serif
                        )

                        Text(
                            text = "+",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText,
                            modifier = Modifier
                                .clickable {
                                    currentYearMonth = currentYearMonth.plusMonths(1)
                                }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // Dias da Semana
                    val daysOfWeek = listOf("Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        daysOfWeek.forEach { dayName ->
                            Text(
                                text = dayName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Grid de Dias do Mês
                    val firstDayOfMonth = currentYearMonth.atDay(1)
                    val daysInMonth = currentYearMonth.lengthOfMonth()
                    val firstDayOfWeekIndex = (firstDayOfMonth.dayOfWeek.value % 7)

                    val totalCells = ((firstDayOfWeekIndex + daysInMonth + 6) / 7) * 7

                    for (weekIndex in 0 until (totalCells / 7)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (dayCol in 0..6) {
                                val cellIndex = weekIndex * 7 + dayCol
                                val dayNumber = cellIndex - firstDayOfWeekIndex + 1

                                if (dayNumber in 1..daysInMonth) {
                                    val date = currentYearMonth.atDay(dayNumber)
                                    val isSelected = selectedDate == date
                                    val isHoliday = holidaysByDate.containsKey(date)

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                selectedDate = date
                                                onDayClick(date)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = dayNumber.toString(),
                                                fontSize = 15.sp,
                                                fontWeight = if (isSelected || isHoliday) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isHoliday) PrimaryNavy else DarkText,
                                                textAlign = TextAlign.Center
                                            )

                                            // Indicador visual de Feriado (Ponto azul em destaque)
                                            if (isHoliday) {
                                                Spacer(Modifier.height(2.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .background(PrimaryNavy, shape = CircleShape)
                                                )
                                            } else {
                                                Spacer(Modifier.height(7.dp))
                                            }
                                        }
                                    }
                                } else {
                                    Box(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 📢 CARD DE DETALHES DA DATA SELECIONADA E LISTA DE FERIADOS DO MÊS
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // Se uma data foi clicada pelo usuário
                if (selectedDate != null) {
                    val date = selectedDate!!
                    val selectedHoliday = holidaysByDate[date]

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                if (selectedHoliday != null) {
                                    Text(
                                        text = "🎉 Feriado em ${date.toBr()}:",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryNavy
                                    )
                                    Text(
                                        text = selectedHoliday.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = DarkText,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                } else {
                                    Text(
                                        text = "Data selecionada: ${date.toBr()}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText
                                    )
                                }

                                Spacer(Modifier.height(10.dp))

                                // Botão de Adicionar Atividade para a data selecionada
                                Button(
                                    onClick = { onAddActivityForDate(date) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Adicionar Atividade",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Adicionar Atividade Nesta Data",
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bloco com os Feriados do Mês Exibido
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "Feriados do Mês:",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )

                            Spacer(Modifier.height(6.dp))

                            if (monthHolidays.isEmpty()) {
                                Text(
                                    text = "Nenhum feriado neste mês.",
                                    fontSize = 14.sp,
                                    color = GrayText
                                )
                            } else {
                                monthHolidays.forEachIndexed { idx, holiday ->
                                    if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = holiday.date.toBr(),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryNavy
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = holiday.name,
                                            fontSize = 14.sp,
                                            color = DarkText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
