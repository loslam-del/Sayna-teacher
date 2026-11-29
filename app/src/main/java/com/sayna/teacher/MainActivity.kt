package com.sayna.teacher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF28232D)
private val Plum = Color(0xFF72566F)
private val Paper = Color(0xFFF6F1F5)
private val Rose = Color(0xFFEADCE8)
private val Lilac = Color(0xFFBDA9C1)
private val subjects = listOf(
    "Алгебра" to "Дроби, формулы, уравнения",
    "Геометрия" to "Теоремы, чертежи, доказательства",
    "Физика" to "Формулы, величины, задачи",
    "Химия" to "Элементы, формулы, реакции",
    "Русский язык" to "Орфография, пунктуация, грамматика",
    "История" to "События, даты, причины и итоги",
    "Биология" to "Клетка, организм, системы органов",
    "География" to "Карты, климат, природные зоны",
    "Английский язык" to "Грамматика, слова, чтение"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("sayna_progress", MODE_PRIVATE)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Plum, background = Paper, surface = Color.White)) {
                SeinaApp(prefs.getInt("points", 0), { prefs.edit().putInt("points", it).apply() },
                    prefs.getString("persona", "Цундере") ?: "Цундере",
                    { prefs.edit().putString("persona", it).apply() })
            }
        }
    }
}

@Composable
private fun SeinaApp(savedPoints: Int, onPoints: (Int) -> Unit, savedPersona: String, onPersona: (String) -> Unit) {
    var page by remember { mutableStateOf("Главная") }
    var points by remember { mutableIntStateOf(savedPoints) }
    var subject by remember { mutableStateOf("Алгебра") }
    var answer by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }
    var persona by remember { mutableStateOf(savedPersona) }
    var mood by remember { mutableStateOf("Обычная") }
    var message by remember { mutableStateOf("") }
    var chat by remember { mutableStateOf(listOf("С-Слушай! Раз уж ты открыл приложение, давай займёмся делом. Не то чтобы я ждала…")) }
    var lessonIndex by remember { mutableIntStateOf(0) }

    Scaffold(containerColor = Paper, bottomBar = {
        NavigationBar(containerColor = Color.White) {
            listOf("Главная", "Предметы", "Практика", "Прогресс", "Чат").forEach { tab ->
                NavigationBarItem(selected = page == tab, onClick = { page = tab },
                    icon = { Text(when(tab) { "Главная" -> "⌂"; "Предметы" -> "▤"; "Практика" -> "✎"; "Прогресс" -> "↗"; else -> "♡" }, fontSize = 20.sp) },
                    label = { Text(tab, fontSize = 10.sp) })
            }
        }
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Spacer(Modifier.height(8.dp)); Text("SAYNA TEACHER  •  OFFLINE", color = Plum, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            when(page) {
                "Главная" -> {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Ink), shape = RoundedCornerShape(24.dp)) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                SeinaSprite(mood, Modifier.size(118.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Ну наконец-то!", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(6.dp))
                                    Text("Выбирай предмет. Сегодня мы точно разберёмся с тем, что не получается.", color = Rose, fontSize = 13.sp)
                                    Text("✦ Сейна • $persona", color = Color(0xFFE6CBE1), fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    item { SectionTitle("Продолжить обучение") }
                    item { SubjectCard("Алгебра", "Дроби, формулы и преобразования", "x²") { subject="Алгебра"; page="Практика" } }
                    item { SubjectCard("Геометрия", "Чертежи, углы и доказательства", "△") { subject="Геометрия"; page="Практика" } }
                    item { SectionTitle("Все предметы") }
                    items(subjects.drop(2)) { (name, desc) -> SubjectCard(name, desc, "✦") { subject=name; page="Практика" } }
                    item { OutlinedButton(onClick={page="Настройки"}, modifier=Modifier.fillMaxWidth()) { Text("Настроить характер Сайны") } }
                }
                "Предметы" -> {
                    item { SectionTitle("Предметы • 8 класс") }
                    item { Text("Выбери предмет, чтобы открыть уроки и задания.", color=Plum) }
                    items(subjects) { (name, desc) -> SubjectCard(name, desc, "›") { subject=name; lessonIndex=0; answer=""; feedback=""; page="Практика" } }
                }
                "Практика" -> {
                    item { SectionTitle(subject) }
                    item {
                        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            subjects.take(2).forEach { (name,_) -> FilterChip(selected=subject==name,onClick={subject=name;answer="";feedback=""},label={Text(name)}) }
                        }
                    }
                    when(subject) {
                        "Алгебра" -> AlgebraLesson(answer, {answer=it}, feedback, { feedback=it; mood=if(it.startsWith("Пока") || it.startsWith("Не")) "Недовольная" else "Обычная" }, { points+=10; onPoints(points); mood="Довольная" })
                        "Геометрия" -> GeometryLesson(answer, {answer=it}, feedback, {feedback=it}, {points+=10;onPoints(points);mood="Довольная"})
                        "Физика" -> FormulaLesson("Физика","Скорость", "v = s / t", "Путь 120 м пройден за 20 секунд. Найди скорость.", "6", "Скорость равна пути, делённому на время: 120 / 20 = 6 м/с.", answer,{answer=it},feedback,{feedback=it;mood=if(it.startsWith("Не") || it.startsWith("Пока")) "Недовольная" else "Обычная"},{points+=10;onPoints(points);mood="Довольная"})
                        "Химия" -> FormulaLesson("Химия","Формула воды","H₂O","Сколько атомов водорода входит в одну молекулу воды?","2","Индекс 2 после H показывает два атома водорода.",answer,{answer=it},feedback,{feedback=it;mood=if(it.startsWith("Не") || it.startsWith("Пока")) "Недовольная" else "Обычная"},{points+=10;onPoints(points);mood="Довольная"})
                        "Русский язык" -> FormulaLesson("Русский язык","Проверяемая безударная гласная","Подбери проверочное слово","Вставь пропущенную букву: тр_ва. Напиши букву.","а","Проверочное слово — травы. Под ударением слышим А.",answer,{answer=it},feedback,{feedback=it},{points+=10;onPoints(points);mood="Довольная"})
                        "История" -> FormulaLesson("История","Причины и последствия","Событие → причины → ход → итоги","Как называется результат исторического события?","итог","Итоги — последствия и результаты события. В истории важно объяснять не только что произошло, но и почему.",answer,{answer=it},feedback,{feedback=it},{points+=10;onPoints(points);mood="Довольная"})
                        "Биология" -> FormulaLesson("Биология","Клетка","Ядро • мембрана • цитоплазма","Какая структура клетки хранит наследственную информацию?","ядро","В школьной модели клетки ядро содержит основную часть наследственной информации.",answer,{answer=it},feedback,{feedback=it},{points+=10;onPoints(points);mood="Довольная"})
                        "География" -> FormulaLesson("География","Планета Земля","Экватор делит Землю на полушария","Как называется самая большая параллель Земли?","экватор","Экватор — самая большая параллель, равноудалённая от полюсов.",answer,{answer=it},feedback,{feedback=it},{points+=10;onPoints(points);mood="Довольная"})
                        else -> FormulaLesson("Английский язык","Глагол to be","am • is • are","Выбери форму: She ___ a student. Напиши слово.","is","С местоимением She используется is.",answer,{answer=it},feedback,{feedback=it},{points+=10;onPoints(points);mood="Довольная"})
                    }
                    item { OutlinedButton(onClick={page="Предметы"},modifier=Modifier.fillMaxWidth()){Text("Вернуться к предметам")} }
                }
                "Прогресс" -> {
                    item { SectionTitle("Твой прогресс") }
                    item { Card(shape=RoundedCornerShape(20.dp)) { Column(Modifier.padding(20.dp)) { Text("$points баллов",fontSize=30.sp,fontWeight=FontWeight.Bold,color=Plum); Text("За правильные ответы в тренировках",color=Ink) } } }
                    item { Text("Продолжай заниматься понемногу. Повторение помогает закрепить знания.",color=Ink) }
                }
                "Настройки" -> {
                    item { SectionTitle("Характер Сайны") }
                    item { SeinaSprite(mood,Modifier.size(150.dp).fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally)) }
                    item { Text("Выбери манеру общения. Персонаж останется Сайной, изменится только поведение.",color=Plum) }
                    items(listOf("Цундере","Дружелюбная","Строгий преподаватель","Спокойная","Весёлая")) { option ->
                        Card(modifier=Modifier.fillMaxWidth().clickable { persona=option;onPersona(option) }, colors=CardDefaults.cardColors(containerColor=if(persona==option) Rose else Color.White)) {
                            Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically) { Text(option,Modifier.weight(1f),fontWeight=FontWeight.SemiBold); if(persona==option) Text("✓",color=Plum) }
                        }
                    }
                    item { Button(onClick={page="Главная"},modifier=Modifier.fillMaxWidth()){Text("Готово")} }
                }
                else -> {
                    item { SectionTitle("Диалог с Сайной") }
                    item { Row(verticalAlignment=Alignment.CenterVertically) { SeinaSprite(mood,Modifier.size(100.dp)); Column { Text("Сейна",fontWeight=FontWeight.Bold,fontSize=18.sp); Text("Режим: $persona",color=Plum) } } }
                    items(chat) { line -> Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(16.dp)){Text(line,Modifier.padding(14.dp),color=Ink)} }
                    item {
                        OutlinedTextField(value=message,onValueChange={message=it},label={Text("Напиши сообщение…")},modifier=Modifier.fillMaxWidth())
                        Button(onClick={
                            if(message.isNotBlank()) {
                                val q=message.trim()
                                chat=chat+"Ты: $q"+tutorReply(q,persona)
                                message=""
                            }
                        },modifier=Modifier.fillMaxWidth()){Text("Отправить")}
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable private fun AlgebraLesson(answer:String,onAnswer:(String)->Unit,feedback:String,onFeedback:(String)->Unit,onCorrect:()->Unit) {
    Text("Тема 1 • Сокращение алгебраических дробей",fontWeight=FontWeight.Bold,color=Ink)
    Card(colors=CardDefaults.cardColors(containerColor=Color.White)) { Column(Modifier.padding(16.dp)) {
        Text("Правило",fontWeight=FontWeight.Bold,color=Plum)
        Text("Сначала разложи числитель и знаменатель на множители. Затем сократи только одинаковые множители. Нельзя сокращать отдельные слагаемые!",color=Ink)
        Spacer(Modifier.height(10.dp)); Text("(x² − 9) / (x − 3)",fontSize=23.sp,fontWeight=FontWeight.Bold,color=Ink)
        Text("x² − 9 = (x − 3)(x + 3)",color=Plum)
        Text("Ответ: x + 3, при x ≠ 3",fontWeight=FontWeight.SemiBold,color=Ink)
    } }
    Text("Попробуй сам: упрости (x² − 16) / (x − 4), при x ≠ 4",color=Ink)
    OutlinedTextField(value=answer,onValueChange=onAnswer,label={Text("Ответ")},modifier=Modifier.fillMaxWidth())
    Button(onClick={
        if(answer.replace(" ","").lowercase()=="x+4") { onFeedback("Хм… верно! Разность квадратов: (x−4)(x+4). Не думай, что я слишком впечатлена. +10 баллов.");onCorrect() }
        else onFeedback("Пока нет. Подсказка: x² − 16 = (x − 4)(x + 4). Теперь сократи общий множитель.")
    },modifier=Modifier.fillMaxWidth()){Text("Проверить ответ")}
    if(feedback.isNotBlank()) Text(feedback,color=Plum,fontWeight=FontWeight.Medium)
}
@Composable private fun GeometryLesson(answer:String,onAnswer:(String)->Unit,feedback:String,onFeedback:(String)->Unit,onCorrect:()->Unit) {
    Text("Тема 1 • Углы равнобедренного треугольника",fontWeight=FontWeight.Bold,color=Ink)
    Card(colors=CardDefaults.cardColors(containerColor=Color.White)){Column(Modifier.padding(12.dp)){
        TriangleDiagram()
        Text("Если AB = AC, то углы при основании B и C равны. Сумма углов треугольника — 180°.",color=Ink)
    }}
    Text("Угол A равен 40°. Найди угол B. Ответ введи числом.",color=Ink)
    OutlinedTextField(value=answer,onValueChange=onAnswer,label={Text("Градусы")},modifier=Modifier.fillMaxWidth())
    Button(onClick={
        if(answer.trim().replace("°","")=="70"){onFeedback("Да, 70°! Сначала 180° − 40° = 140°, затем 140° / 2 = 70°. Неплохо… +10 баллов.");onCorrect()}
        else onFeedback("Подумай ещё. Два угла при основании равны, вместе они дают 180° − 40°. Раздели остаток пополам.")
    },modifier=Modifier.fillMaxWidth()){Text("Проверить ответ")}
    if(feedback.isNotBlank()) Text(feedback,color=Plum,fontWeight=FontWeight.Medium)
}
@Composable private fun FormulaLesson(subject:String,title:String,formula:String,question:String,expected:String,explanation:String,answer:String,onAnswer:(String)->Unit,feedback:String,onFeedback:(String)->Unit,onCorrect:()->Unit) {
    Text("$subject • $title",fontWeight=FontWeight.Bold,color=Ink)
    Card(colors=CardDefaults.cardColors(containerColor=Color.White)){Column(Modifier.padding(16.dp)){Text(formula,fontSize=24.sp,fontWeight=FontWeight.Bold,color=Plum);Text(question,color=Ink);Text("Подумай и запиши короткий ответ.",color=Plum,fontSize=12.sp)}}
    OutlinedTextField(value=answer,onValueChange=onAnswer,label={Text("Твой ответ")},modifier=Modifier.fillMaxWidth())
    Button(onClick={
        if(answer.trim().equals(expected,ignoreCase=true)){onFeedback("Правильно! $explanation +10 баллов.");onCorrect()}
        else onFeedback("Не совсем. $explanation Попробуй ещё раз.")
    },modifier=Modifier.fillMaxWidth()){Text("Проверить")}
    if(feedback.isNotBlank()) Text(feedback,color=Plum,fontWeight=FontWeight.Medium)
}

@Composable private fun SeinaSprite(mood:String,modifier:Modifier=Modifier) {
    Canvas(modifier) {
        val w=size.width; val h=size.height
        // Original simplified vector sprite: pale hair, twin black ribbons, dark outfit and expressive face.
        drawOval(Color(0xFFE9E1E8),Offset(w*.12f,h*.08f),Size(w*.76f,h*.78f))
        drawRoundRect(Color(0xFF29242E),Offset(w*.23f,h*.62f),Size(w*.54f,h*.37f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(w*.12f))
        drawOval(Color(0xFFFFE8E8),Offset(w*.25f,h*.19f),Size(w*.50f,h*.48f))
        // bangs
        val bangs=Path().apply{moveTo(w*.25f,h*.32f);quadraticTo(w*.35f,h*.03f,w*.55f,h*.18f);quadraticTo(w*.72f,h*.12f,w*.77f,h*.34f);quadraticTo(w*.58f,h*.28f,w*.48f,h*.43f);quadraticTo(w*.40f,h*.29f,w*.25f,h*.32f);close()}
        drawPath(bangs,Color(0xFFF5EDF3))
        // ribbons
        drawLine(Color(0xFF24212A),Offset(w*.22f,h*.22f),Offset(w*.04f,h*.12f),w*.12f,cap=StrokeCap.Round)
        drawLine(Color(0xFF24212A),Offset(w*.78f,h*.22f),Offset(w*.96f,h*.12f),w*.12f,cap=StrokeCap.Round)
        val eye=if(mood=="Довольная") Color(0xFF668477) else Color(0xFF536F6A)
        drawOval(eye,Offset(w*.34f,h*.43f),Size(w*.11f,h*.035f));drawOval(eye,Offset(w*.57f,h*.43f),Size(w*.11f,h*.035f))
        when(mood) {
            "Недовольная" -> { drawLine(Ink,Offset(w*.33f,h*.39f),Offset(w*.45f,h*.37f),w*.018f);drawLine(Ink,Offset(w*.55f,h*.37f),Offset(w*.67f,h*.39f),w*.018f);drawLine(Ink,Offset(w*.45f,h*.55f),Offset(w*.57f,h*.55f),w*.018f) }
            "Смущённая" -> { drawCircle(Color(0xFFE9A2A9),w*.045f,Offset(w*.31f,h*.52f));drawCircle(Color(0xFFE9A2A9),w*.045f,Offset(w*.69f,h*.52f));drawOval(Ink,Offset(w*.47f,h*.53f),Size(w*.06f,h*.045f)) }
            "Довольная" -> { drawArc(Ink,190f,160f,false,Offset(w*.43f,h*.48f),Size(w*.15f,h*.10f),style=androidx.compose.ui.graphics.drawscope.Stroke(w*.018f)) }
            else -> drawLine(Ink,Offset(w*.46f,h*.54f),Offset(w*.54f,h*.54f),w*.018f)
        }
    }
}

@Composable private fun TriangleDiagram() {
    Canvas(Modifier.fillMaxWidth().height(205.dp).background(Color(0xFFFCFAFC),RoundedCornerShape(16.dp)).padding(12.dp)) {
        val a=Offset(size.width*.5f,size.height*.12f); val b=Offset(size.width*.17f,size.height*.86f); val c=Offset(size.width*.83f,size.height*.86f)
        drawLine(Plum,a,b,5f);drawLine(Plum,a,c,5f);drawLine(Plum,b,c,5f)
        drawCircle(Color(0xFFB36C91),7f,a);drawCircle(Color(0xFFB36C91),7f,b);drawCircle(Color(0xFFB36C91),7f,c)
        drawContext.canvas.nativeCanvas.apply {
            val p=android.graphics.Paint().apply{color=android.graphics.Color.DKGRAY;textSize=34f;isAntiAlias=true}
            drawText("A",a.x+8,a.y,p);drawText("B",b.x-25,b.y+30,p);drawText("C",c.x+8,c.y+30,p)
            p.color=android.graphics.Color.rgb(114,86,111);p.textSize=28f
            drawText("40°",a.x-18,a.y+55,p);drawText("?",b.x+10,b.y-8,p)
        }
    }
}

@Composable private fun SectionTitle(s:String){Text(s,fontSize=23.sp,fontWeight=FontWeight.Bold,color=Ink)}
@Composable private fun SubjectCard(title:String,desc:String,mark:String,click:()->Unit){
    Card(onClick=click,colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){
        Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.size(44.dp).background(Rose,CircleShape),contentAlignment=Alignment.Center){Text(mark,color=Plum,fontSize=21.sp,fontWeight=FontWeight.Bold)}
            Spacer(Modifier.width(13.dp));Column(Modifier.weight(1f)){Text(title,fontWeight=FontWeight.Bold,fontSize=16.sp,color=Ink);Text(desc,color=Plum,fontSize=12.sp)}
            Text("›",color=Plum,fontSize=27.sp)
        }
    }
}
private fun tutorReply(q:String,persona:String):String {
    val lower=q.lowercase()
    val body=when {
        "дроб" in lower -> "Алгебраические дроби упрощают так: разложи числитель и знаменатель на множители, найди общий множитель и сократи его. Слагаемые сокращать нельзя."
        "геометр" in lower || "угол" in lower -> "В геометрии сначала выпиши дано и что нужно доказать или найти. Затем отметь равные стороны и углы на чертеже и выбери подходящую теорему."
        "физ" in lower -> "В физике начни с «Дано», переведи величины в СИ, запиши формулу, подставь числа и укажи единицы измерения."
        "хими" in lower -> "В химии сначала определи символы элементов и индексы в формуле. Индекс показывает число атомов данного элемента."
        else -> "Я пока использую встроенные учебные подсказки, а не полноценную языковую модель. Скажи, какой предмет и параграф разбираем, и я помогу по шагам."
    }
    return when(persona) {
        "Дружелюбная" -> "Сейна: Давай разберёмся! $body"
        "Строгий преподаватель" -> "Сейна: Внимательно. $body Теперь попробуй объяснить правило своими словами."
        "Спокойная" -> "Сейна: Хорошо, начнём спокойно. $body"
        "Весёлая" -> "Сейна: О, интересный вопрос! $body"
        else -> "Сейна: Ч-что? Ладно, объясню. $body И не думай, что я буду решать всё за тебя!"
    }
}
