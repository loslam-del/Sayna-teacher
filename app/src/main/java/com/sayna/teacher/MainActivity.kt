package com.sayna.teacher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF211E27)
private val Plum = Color(0xFF6D526D)
private val Paper = Color(0xFFF7F3F7)
private val Rose = Color(0xFFE9DCE8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("sayna_progress", MODE_PRIVATE)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Plum, background = Paper, surface = Color.White)) {
                SaynaApp(
                    savedPoints = prefs.getInt("points", 0),
                    onPoints = { prefs.edit().putInt("points", it).apply() }
                )
            }
        }
    }
}

@Composable
private fun SaynaApp(savedPoints: Int, onPoints: (Int) -> Unit) {
    var page by remember { mutableStateOf("Главная") }
    var points by remember { mutableIntStateOf(savedPoints) }
    var subject by remember { mutableStateOf("Алгебра") }
    var answer by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }
    var chat by remember { mutableStateOf(listOf("С-Слушай внимательно! Сегодня будем заниматься. Не то чтобы я специально для тебя готовилась…")) }
    var message by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Paper,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf("Главная", "Предметы", "Практика", "Прогресс", "Чат").forEach {
                    NavigationBarItem(selected = page == it, onClick = { page = it }, icon = {
                        Text(when(it) { "Главная" -> "⌂"; "Предметы" -> "▤"; "Практика" -> "✎"; "Прогресс" -> "↗"; else -> "♡" }, fontSize = 20.sp)
                    }, label = { Text(it, fontSize = 10.sp) })
                }
            }
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Spacer(Modifier.height(8.dp)); Text("SAYNA  /  ЛИЧНЫЙ РЕПЕТИТОР", color = Plum, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            when (page) {
                "Главная" -> {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Ink), shape = RoundedCornerShape(24.dp)) {
                            Column(Modifier.padding(20.dp)) {
                                Text("Привет. Ты опять откладывал учёбу?", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text("Ладно, начнём с малого. Выбирай предмет — и не смей угадывать ответы.", color = Rose)
                                Spacer(Modifier.height(18.dp))
                                Text("✦  Сайна • режим цундере", color = Color(0xFFE8CFE2), fontSize = 13.sp)
                            }
                        }
                    }
                    item { SectionTitle("Продолжить обучение") }
                    item { SubjectCard("Алгебра", "Дроби, формулы и преобразования") { subject = "Алгебра"; page = "Практика" } }
                    item { SubjectCard("Геометрия", "Чертежи, углы, треугольники") { subject = "Геометрия"; page = "Практика" } }
                    item { SubjectCard("Другие предметы", "Физика, химия, русский и история") { page = "Предметы" } }
                }
                "Предметы" -> {
                    item { SectionTitle("Предметы • 8 класс") }
                    listOf("Алгебра" to "Дроби • уравнения • формулы", "Геометрия" to "Углы • треугольники • четырёхугольники", "Физика" to "Величины • законы • задачи", "Химия" to "Формулы • реакции • расчёты", "Русский язык" to "Орфография • пунктуация • грамматика", "История" to "Параграфы • даты • причинно-следственные связи").forEach { (name, desc) ->
                        item { SubjectCard(name, desc) { subject = name; page = "Практика" } }
                    }
                }
                "Практика" -> {
                    item { SectionTitle("Практика") }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = subject == "Алгебра", onClick = { subject = "Алгебра"; feedback = ""; answer = "" }, label = { Text("Алгебра") })
                            FilterChip(selected = subject == "Геометрия", onClick = { subject = "Геометрия"; feedback = ""; answer = "" }, label = { Text("Геометрия") })
                        }
                    }
                    if (subject == "Геометрия") {
                        item { Text("Чертёж: треугольник ABC", fontWeight = FontWeight.SemiBold) }
                        item { TriangleDiagram() }
                        item { Text("В равнобедренном треугольнике угол A = 40°. Чему равен угол B, если AB = AC?", color = Ink) }
                    } else {
                        item { Text("Упростите дробь: (x² − 9) / (x − 3), при x ≠ 3", color = Ink, fontWeight = FontWeight.Medium) }
                        item { Text("Подсказка: разложи числитель как разность квадратов.", color = Plum) }
                    }
                    item {
                        OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text("Твой ответ") }, modifier = Modifier.fillMaxWidth())
                        Button(onClick = {
                            val correct = if (subject == "Геометрия") answer.trim().replace("°","") == "70" else answer.trim().replace(" ","") == "x+3"
                            feedback = if (correct) {
                                points += 10; onPoints(points)
                                "Хм… правильно. Неплохо справился. +10 баллов. Только не зазнавайся!"
                            } else if (subject == "Геометрия") "Не-а. Углы при основании равны. Сумма углов треугольника — 180°. Попробуй ещё раз." else "Почти, но проверь разложение x² − 9 = (x − 3)(x + 3). Сокращать можно только общий множитель."
                        }, modifier = Modifier.fillMaxWidth()) { Text("Проверить") }
                        if (feedback.isNotBlank()) { Text(feedback, color = Plum, fontWeight = FontWeight.Medium) }
                    }
                }
                "Прогресс" -> {
                    item { SectionTitle("Твой прогресс") }
                    item { Card { Column(Modifier.padding(20.dp)) { Text("$points баллов", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Plum); Text("За правильные ответы в тренировках") } } }
                    item { Text("Завершённые уроки и освоенные темы появятся здесь по мере обучения.", color = Ink) }
                }
                else -> {
                    item { SectionTitle("Поговорить с Сайной") }
                    items(chat.size) { i -> Card(colors = CardDefaults.cardColors(containerColor = Color.White)) { Text(chat[i], Modifier.padding(14.dp), color = Ink) } }
                    item {
                        OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Напиши Сайне…") }, modifier = Modifier.fillMaxWidth())
                        Button(onClick = {
                            if (message.isNotBlank()) {
                                val q = message.trim()
                                chat = chat + "Ты: $q" + "Сайна: Я пока работаю в базовом офлайн-режиме. Могу помочь с тренировочными заданиями по алгебре и геометрии. Сформулируй вопрос точнее — разберём его по шагам!"
                                message = ""
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Отправить") }
                    }
                }
            }
            item { Spacer(Modifier.height(18.dp)) }
        }
    }
}

@Composable private fun SectionTitle(s: String) { Text(s, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink) }
@Composable private fun SubjectCard(title: String, desc: String, click: () -> Unit) {
    Card(onClick = click, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink); Text(desc, color = Plum, fontSize = 12.sp) }
            Text("›", color = Plum, fontSize = 28.sp)
        }
    }
}
@Composable private fun TriangleDiagram() {
    Canvas(Modifier.fillMaxWidth().height(190.dp).background(Color.White, RoundedCornerShape(16.dp)).padding(12.dp)) {
        val a = Offset(size.width * .5f, size.height * .12f)
        val b = Offset(size.width * .18f, size.height * .86f)
        val c = Offset(size.width * .82f, size.height * .86f)
        drawLine(Plum, a, b, 5f); drawLine(Plum, a, c, 5f); drawLine(Plum, b, c, 5f)
        drawCircle(Color(0xFFB36C91), 7f, a); drawCircle(Color(0xFFB36C91), 7f, b); drawCircle(Color(0xFFB36C91), 7f, c)
    }
}
