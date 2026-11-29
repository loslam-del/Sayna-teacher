package com.sayna.teacher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

private val Ink = Color(0xFF242333)
private val Muted = Color(0xFF777687)
private val Plum = Color(0xFF6554C0)
private val Paper = Color(0xFFF6F6FB)
private val Rose = Color(0xFFEFEDFA)
private val Lilac = Color(0xFFE5E1FA)
private val White = Color.White

private data class Subject(val name:String,val subtitle:String,val mark:String,val color:Color)
private val subjectList = listOf(
    Subject("Алгебра","Выражения, дроби и уравнения","x²",Color(0xFFECE1F2)),
    Subject("Геометрия","Фигуры, углы и доказательства","△",Color(0xFFE2EAF4)),
    Subject("Физика","Величины, формулы и задачи","∑",Color(0xFFE3EEE9)),
    Subject("Химия","Элементы и химические формулы","⚗",Color(0xFFF2E8DD)),
    Subject("Русский язык","Орфография и пунктуация","А",Color(0xFFF3E2E7)),
    Subject("История","События, причины и итоги","⌛",Color(0xFFECE8DA)),
    Subject("Биология","Клетка и живые организмы","❀",Color(0xFFE2EEE2)),
    Subject("География","Земля, карты и климат","◎",Color(0xFFE0EBF0)),
    Subject("Английский","Грамматика и словарный запас","Aa",Color(0xFFEAE4F2))
)
private data class Exercise(val title:String,val rule:String,val question:String,val answer:String,val explanation:String,val hint:String)

private val exercises = mapOf(
    "Алгебра" to Exercise("Сокращение алгебраических дробей","Разложи числитель и знаменатель на множители. Сокращать можно только одинаковые множители, а не отдельные слагаемые.","Упрости (x² − 25) / (x − 5). Напиши результат без пробелов.","x+5","Шаг 1. Узнаём разность квадратов: x² − 25 = (x − 5)(x + 5).\nШаг 2. Записываем дробь: ((x − 5)(x + 5)) / (x − 5).\nШаг 3. Сокращаем одинаковый множитель (x − 5). Получаем x + 5. Ограничение: x ≠ 5.","Вспомни формулу разности квадратов: a² − b² = (a − b)(a + b)."),
    "Геометрия" to Exercise("Углы равнобедренного треугольника","В равнобедренном треугольнике углы при основании равны. Сумма углов любого треугольника равна 180°.","AB = AC, угол A = 40°. Найди угол B. Введи только число.","70","Шаг 1. Сумма углов треугольника равна 180°.\nШаг 2. На два равных угла у основания остаётся 180° − 40° = 140°.\nШаг 3. Делим поровну: 140° : 2 = 70°. Значит, угол B равен 70°.","Сначала вычти угол A из 180°, затем раздели остаток на 2."),
    "Физика" to Exercise("Равномерное движение","Скорость равна отношению пути ко времени: v = s / t.","Путь 150 м пройден за 30 с. Найди скорость в м/с.","5","Шаг 1. Записываем формулу скорости: v = s / t.\nШаг 2. Подставляем данные: v = 150 м / 30 с.\nШаг 3. Делим 150 на 30 и получаем 5 м/с.","Раздели весь путь на время движения."),
    "Химия" to Exercise("Состав молекулы воды","Химическая формула H₂O показывает состав одной молекулы. Индекс относится к символу перед ним.","Сколько атомов водорода в молекуле H₂O?","2","Шаг 1. Смотрим на H₂: индекс 2 относится к водороду.\nШаг 2. Значит, атомов H — два.\nШаг 3. У O индекса нет, поэтому кислород один. Всего в молекуле три атома.","Посмотри на маленькую цифру после символа H."),
    "Русский язык" to Exercise("Проверяемая безударная гласная","Чтобы проверить безударную гласную в корне, подбери однокоренное слово, где эта гласная стоит под ударением.","Вставь букву: тр_ва. Напиши одну букву.","а","Шаг 1. В слове «трава» гласная в корне без ударения.\nШаг 2. Подбираем однокоренное слово «травы».\nШаг 3. Проверяем: под ударением слышится А, поэтому пишем «трава».","Подбери форму или однокоренное слово: много чего?"),
    "История" to Exercise("Работа с историческим событием","Историческое событие изучают через причины, ход, участников и последствия.","Как называется то, к чему привело историческое событие?","последствия","Шаг 1. Причины отвечают на вопрос «почему событие началось?».\nШаг 2. Последствия отвечают на вопрос «что изменилось после него?».\nШаг 3. Поэтому результаты события называются последствиями.","Это то, что произошло после события."),
    "Биология" to Exercise("Строение клетки","В школьной модели клетки ядро хранит основную часть наследственной информации; мембрана отделяет клетку от среды.","Какая структура клетки содержит основную часть наследственной информации?","ядро","Шаг 1. Вспоминаем основные части клетки: мембрана, цитоплазма и ядро.\nШаг 2. Ядро хранит основную часть наследственной информации.\nШаг 3. Поэтому правильный ответ — ядро.","Это органоид, который часто называют центром управления клеткой."),
    "География" to Exercise("Параллели и экватор","Экватор — нулевая параллель, которая делит Землю на Северное и Южное полушария.","Как называется самая большая параллель Земли?","экватор","Шаг 1. Параллели — воображаемые окружности, проведённые параллельно экватору.\nШаг 2. Самая длинная из них проходит посередине Земли.\nШаг 3. Это экватор, или нулевая параллель.","Это нулевая параллель."),
    "Английский" to Exercise("Глагол to be","В Present Simple с he, she, it используется форма is; с I — am; с you, we, they — are.","She ___ a student. Введи пропущенное слово.","is","Шаг 1. Определяем подлежащее: She — она.\nШаг 2. В Present Simple после he, she, it ставим is.\nШаг 3. Получаем предложение: She is a student.","She — это третье лицо единственного числа.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs=getSharedPreferences("seina_app",MODE_PRIVATE)
        setContent {
            val vm:LocalAiViewModel = viewModel()
            SeinaTheme {
                SeinaApp(
                    savedPoints=prefs.getInt("points",0),
                    savedPersona=prefs.getString("persona","Цундере") ?: "Цундере",
                    savedModel=prefs.getString("model_path",null),
                    savedCompleted=prefs.getString("completed","") ?: "",
                    onSavePoints={prefs.edit().putInt("points",it).apply()},
                    onSavePersona={prefs.edit().putString("persona",it).apply()},
                    onSaveModel={prefs.edit().putString("model_path",it).apply()},
                    onSaveCompleted={prefs.edit().putString("completed",it.joinToString("|")).apply()},
                    ai=vm
                )
            }
        }
    }
}

@Composable
private fun SeinaTheme(content:@Composable ()->Unit) {
    MaterialTheme(
        colorScheme=lightColorScheme(primary=Plum,onPrimary=White,secondary=Color(0xFFA98AA8),background=Paper,surface=White,onSurface=Ink, surfaceVariant=Rose,onSurfaceVariant=Muted),
        typography=Typography(bodyLarge=Typography().bodyLarge.copy(color=Ink),titleLarge=Typography().titleLarge.copy(fontWeight=FontWeight.Bold,color=Ink)),
        content=content
    )
}

@Composable
private fun SeinaApp(savedPoints:Int,savedPersona:String,savedModel:String?,savedCompleted:String,onSavePoints:(Int)->Unit,onSavePersona:(String)->Unit,onSaveModel:(String)->Unit,onSaveCompleted:(Set<String>)->Unit,ai:LocalAiViewModel) {
    var page by remember { mutableStateOf("Главная") }
    var selectedSubject by remember { mutableStateOf("Алгебра") }
    var persona by remember { mutableStateOf(savedPersona) }
    var previewMood by remember { mutableStateOf("Обычная") }
    var points by remember { mutableIntStateOf(savedPoints) }
    var answer by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }
    var completed by remember { mutableStateOf(savedCompleted.split("|").filter { it.isNotBlank() }.toSet()) }
    var chatInput by remember { mutableStateOf("") }
    var chatLines by remember { mutableStateOf(listOf("Сейна: Привет. Выбери тему или задай вопрос — разберём всё по шагам.")) }
    val aiState by ai.state.collectAsStateWithLifecycle()
    LaunchedEffect(savedModel) { if(savedModel != null && File(savedModel).exists()) ai.load(savedModel) }
    val scope= rememberCoroutineScope()
    val context= androidx.compose.ui.platform.LocalContext.current
    val launcher= rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri:Uri? ->
        if(uri!=null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val file=File(context.filesDir,"seina-model.litertlm")
                    context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { output -> input.copyTo(output) } }
                    withContextMain {
                        onSaveModel(file.absolutePath)
                        ai.load(file.absolutePath)
                        page="Настройки"
                    }
                } catch(e:Exception) {
                    withContextMain { chatLines=chatLines+"Сейна: Не удалось скопировать файл модели: ${e.message ?: "ошибка чтения"}" }
                }
            }
        }
    }
    val exercise=exercises[selectedSubject] ?: exercises.getValue("Алгебра")
    Scaffold(
        containerColor=Paper,
        bottomBar={
            if(page!="Практика") NavigationBar(containerColor=White, tonalElevation=0.dp) {
                val tabs=listOf("Главная","Предметы","Профиль")
                val icons=listOf(Icons.Default.Home,Icons.Default.MenuBook,Icons.Default.Person)
                tabs.forEachIndexed { index,tab ->
                    val target=when(tab){"Предметы"->"Предметы";"Профиль"->"Профиль";else->"Главная"}
                    val isSelected=if(tab=="Предметы") page=="Практика"||page=="Предметы" else if(tab=="Профиль") page=="Профиль" else page=="Главная"
                    NavigationBarItem(selected=isSelected,onClick={page=target},
                        icon={Icon(icons[index],contentDescription=tab,tint=if(isSelected) Plum else Muted)},
                        label={Text(tab,fontSize=11.sp,fontWeight=if(isSelected) FontWeight.SemiBold else FontWeight.Normal)},alwaysShowLabel=true)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier=Modifier.fillMaxSize().padding(padding),
            contentPadding=PaddingValues(start=22.dp,end=22.dp,top=24.dp,bottom=32.dp),
            verticalArrangement=Arrangement.spacedBy(20.dp)
        ) {
            if(page!="Практика") item {
                Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
                    Text("SAYNA TEACHER",fontSize=11.sp,fontWeight=FontWeight.Bold,color=Plum,letterSpacing=2.sp)
                    Text(when(page){"Главная"->"Привет!";"Предметы"->"Предметы";"Чат"->"Сейна";else->"Профиль"},fontSize=30.sp,fontWeight=FontWeight.Bold,color=Ink)
                    Text(when(page){"Главная"->"Продолжим учиться в своём темпе";"Предметы"->"Выбери предмет для занятия";"Чат"->"Задай вопрос и разберём его вместе";else->"Настрой помощника под себя"},fontSize=14.sp,color=Muted)
                }
            }
            when(page) {
                "Главная" -> {
                    item {
                        Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                Text("ПРИВЕТ, УЧЕНИК",fontSize=10.sp,fontWeight=FontWeight.Bold,color=Plum,letterSpacing=1.6.sp)
                                Text("Продолжим путь?",fontSize=27.sp,fontWeight=FontWeight.ExtraBold,color=Ink)
                                Text("Сегодня можно пройти ещё один шаг.",fontSize=13.sp,color=Muted)
                            }
                            Image(painterResource(R.drawable.seina_cover),null,Modifier.width(104.dp).height(130.dp),contentScale=ContentScale.Fit)
                        }
                    }
                    item {
                        Card(shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFFE7E2F8)),elevation=CardDefaults.cardElevation(0.dp)) {
                            Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("ТВОЙ УРОВЕНЬ",fontSize=10.sp,fontWeight=FontWeight.Bold,color=Plum,letterSpacing=1.3.sp)
                                        Text("$points XP",fontSize=28.sp,fontWeight=FontWeight.ExtraBold,color=Ink)
                                        Text("${completed.size} из 9 предметов начато",fontSize=12.sp,color=Muted)
                                    }
                                    Box(Modifier.size(62.dp).background(White,CircleShape),contentAlignment=Alignment.Center) {
                                        Text("${completed.size*100/9}%",fontSize=17.sp,fontWeight=FontWeight.ExtraBold,color=Plum)
                                    }
                                }
                                LinearProgressIndicator(progress={completed.size/9f},modifier=Modifier.fillMaxWidth().height(8.dp),color=Plum,trackColor=White)
                            }
                        }
                    }
                    item { Text("ТВОЙ МАРШРУТ",fontSize=11.sp,fontWeight=FontWeight.Bold,color=Muted,letterSpacing=1.4.sp) }
                    item {
                        Card(shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=White),elevation=CardDefaults.cardElevation(0.dp)) {
                            Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Box(Modifier.size(52.dp).background(Color(0xFFECE1F2),CircleShape),contentAlignment=Alignment.Center){Text("x²",fontSize=21.sp,fontWeight=FontWeight.Bold,color=Plum)}
                                    Column(Modifier.weight(1f).padding(start=12.dp)) {
                                        Text("СЛЕДУЮЩИЙ УРОК",fontSize=9.sp,fontWeight=FontWeight.Bold,color=Muted,letterSpacing=1.sp)
                                        Text("Алгебра",fontSize=17.sp,fontWeight=FontWeight.Bold,color=Ink)
                                        Text("Алгебраические дроби",fontSize=11.sp,color=Muted)
                                    }
                                    Text("›",fontSize=28.sp,color=Plum)
                                }
                                Button(onClick={selectedSubject="Алгебра";answer="";feedback="";page="Практика"},modifier=Modifier.fillMaxWidth().height(48.dp),shape=RoundedCornerShape(15.dp),colors=ButtonDefaults.buttonColors(containerColor=Plum)) { Text("Продолжить обучение",fontWeight=FontWeight.Bold) }
                            }
                        }
                    }
                    item { Text("ПРЕДМЕТЫ",fontSize=11.sp,fontWeight=FontWeight.Bold,color=Muted,letterSpacing=1.4.sp) }
                    items(subjectList) { subject ->
                        Row(Modifier.fillMaxWidth().clickable{selectedSubject=subject.name;answer="";feedback="";page="Практика"}.background(White,RoundedCornerShape(18.dp)).padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
                            Box(Modifier.size(44.dp).background(subject.color,CircleShape),contentAlignment=Alignment.Center){Text(subject.mark,fontSize=18.sp,fontWeight=FontWeight.Bold,color=Ink)}
                            Column(Modifier.weight(1f).padding(start=12.dp)) {
                                Text(subject.name,fontSize=14.sp,fontWeight=FontWeight.Bold,color=Ink)
                                Text(subject.subtitle,fontSize=10.sp,color=Muted)
                            }
                            if(subject.name in completed) Text("✓",color=Color(0xFF358568),fontWeight=FontWeight.Bold) else Text("›",fontSize=23.sp,color=Plum)
                        }
                    }
                    item {
                        Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=Ink)) {
                            Row(Modifier.fillMaxWidth().clickable{page="Чат"}.padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
                                Text("✦",fontSize=25.sp,color=Color(0xFFE7DDF8))
                                Column(Modifier.weight(1f).padding(start=12.dp)) {
                                    Text("Спроси Сейну",fontWeight=FontWeight.Bold,color=White,fontSize=15.sp)
                                    Text("Разберём сложную тему вместе",fontSize=11.sp,color=Rose)
                                }
                                Text("→",fontSize=22.sp,color=White)
                            }
                        }
                    }
                }
                "Предметы" -> {
                    item {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Text("Все направления",Modifier.weight(1f),fontSize=18.sp,fontWeight=FontWeight.Bold,color=Ink)
                            Text("${completed.size} / 9",fontSize=12.sp,color=Muted,fontWeight=FontWeight.SemiBold)
                        }
                    }
                    item {
                        Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                            subjectList.chunked(2).forEach { pair ->
                                Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                    pair.forEach { subject ->
                                        Card(modifier=Modifier.weight(1f).height(126.dp).clickable{selectedSubject=subject.name;answer="";feedback="";page="Практика"},shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=White),elevation=CardDefaults.cardElevation(1.dp)) {
                                            Column(Modifier.fillMaxSize().padding(14.dp),verticalArrangement=Arrangement.SpaceBetween) {
                                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                                                    Box(Modifier.size(38.dp).background(subject.color,CircleShape),contentAlignment=Alignment.Center){Text(subject.mark,fontSize=18.sp,fontWeight=FontWeight.Bold,color=Ink)}
                                                    if(subject.name in completed) Text("✓",fontSize=14.sp,color=Color(0xFF358568),fontWeight=FontWeight.Bold)
                                                }
                                                Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                                    Text(subject.name,fontSize=14.sp,fontWeight=FontWeight.Bold,color=Ink)
                                                    Text(subject.subtitle,maxLines=2,fontSize=10.sp,color=Muted,lineHeight=13.sp)
                                                }
                                            }
                                        }
                                    }
                                    if(pair.size==1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                "Практика" -> {
                    item {
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                            IconButton(onClick={page="Предметы"}) { Icon(Icons.Default.Home,contentDescription="Назад",tint=Ink) }
                            Column(Modifier.weight(1f)) {
                                Text("УРОК • ШАГ 1 ИЗ 2",fontSize=10.sp,fontWeight=FontWeight.Bold,color=Plum,letterSpacing=1.5.sp)
                                Text(selectedSubject,fontSize=22.sp,fontWeight=FontWeight.Bold,color=Ink)
                            }
                            Surface(color=White,shape=RoundedCornerShape(14.dp)) { Text("+10 XP",Modifier.padding(horizontal=10.dp,vertical=8.dp),fontSize=11.sp,fontWeight=FontWeight.Bold,color=Plum) }
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth().height(174.dp),verticalAlignment=Alignment.CenterVertically) {
                            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                Text("СЕЙНА • ТВОЙ РЕПЕТИТОР",fontSize=10.sp,color=Plum,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                                Text("Давай разберёмся\nв этом вместе.",fontSize=20.sp,color=Ink,fontWeight=FontWeight.Bold,lineHeight=25.sp)
                                Text("Сначала объяснение, затем практика.",fontSize=12.sp,color=Muted)
                            }
                            Image(painter=painterResource(R.drawable.seina_cover),contentDescription="Сейна",modifier=Modifier.width(138.dp).fillMaxHeight(),contentScale=ContentScale.Fit)
                        }
                    }
                    item {
                        Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
                            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                                Text("Предмет",Modifier.weight(1f),fontSize=15.sp,fontWeight=FontWeight.Bold,color=Ink)
                                Text("Сменить",fontSize=12.sp,color=Plum,fontWeight=FontWeight.SemiBold)
                            }
                            var expanded by remember { mutableStateOf(false) }
                            Box {
                                OutlinedButton(onClick={expanded=true},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(15.dp),contentPadding=PaddingValues(horizontal=14.dp,vertical=12.dp)) {
                                    Text(selectedSubject,Modifier.weight(1f),textAlign=androidx.compose.ui.text.style.TextAlign.Start,color=Ink)
                                    Text("⌄",color=Plum,fontSize=18.sp)
                                }
                                DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) {
                                    subjectList.forEach { s -> DropdownMenuItem(text={Text(s.name)},onClick={selectedSubject=s.name;answer="";feedback="";expanded=false}) }
                                }
                            }
                        }
                    }
                    item {
                        Card(colors=CardDefaults.cardColors(containerColor=White),shape=RoundedCornerShape(24.dp),elevation=CardDefaults.cardElevation(1.dp)) {
                            Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Box(Modifier.size(38.dp).background(Rose,CircleShape),contentAlignment=Alignment.Center){Text(subjectList.first{it.name==selectedSubject}.mark,color=Plum,fontWeight=FontWeight.Bold,fontSize=17.sp)}
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text("ТЕМА УРОКА",fontSize=9.sp,color=Muted,fontWeight=FontWeight.Bold,letterSpacing=1.2.sp)
                                        Text(exercise.title,fontSize=18.sp,fontWeight=FontWeight.Bold,color=Ink,lineHeight=22.sp)
                                    }
                                }
                                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                                    LinearProgressIndicator(progress={0.55f},modifier=Modifier.weight(1f).height(5.dp),color=Plum,trackColor=Rose)
                                    Spacer(Modifier.width(10.dp))
                                    Text("1 из 2",fontSize=10.sp,color=Muted)
                                }
                                Divider(color=Paper)
                                Text("РАЗБЕРЁМ ПРАВИЛО",fontSize=10.sp,fontWeight=FontWeight.Bold,color=Plum,letterSpacing=1.1.sp)
                                Text(exercise.rule,fontSize=14.sp,color=Ink,lineHeight=22.sp)
                                Surface(color=Color(0xFFF5F3FA),shape=RoundedCornerShape(15.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                                        Text("Пример с объяснением",fontSize=13.sp,fontWeight=FontWeight.Bold,color=Ink)
                                        Text(exercise.explanation,fontSize=13.sp,color=Ink,lineHeight=21.sp)
                                    }
                                }
                                if(selectedSubject=="Геометрия") TriangleDiagram()
                                if(selectedSubject=="Алгебра") {
                                    Box(Modifier.fillMaxWidth().background(Paper,RoundedCornerShape(14.dp)).padding(14.dp),contentAlignment=Alignment.Center) {
                                        Text("(x² − 25) / (x − 5) = x + 5",fontSize=19.sp,fontWeight=FontWeight.Bold,color=Plum)
                                    }
                                }
                                Text("Подсказка: ${exercise.hint}",fontSize=12.sp,color=Muted,lineHeight=18.sp)
                            }
                        }
                    }
                    item {
                        Card(colors=CardDefaults.cardColors(containerColor=Color(0xFFEDEAF7)),shape=RoundedCornerShape(24.dp),elevation=CardDefaults.cardElevation(0.dp)) {
                            Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Image(painter=painterResource(R.drawable.seina_cover),contentDescription="Сейна",modifier=Modifier.size(64.dp),contentScale=ContentScale.Fit)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text("Теперь твоя очередь",fontSize=16.sp,fontWeight=FontWeight.Bold,color=Ink)
                                        Text("Реши самостоятельно — я проверю",fontSize=11.sp,color=Muted)
                                    }
                                }
                                Text(exercise.question,fontSize=15.sp,fontWeight=FontWeight.SemiBold,color=Ink,lineHeight=22.sp)
                                OutlinedTextField(value=answer,onValueChange={answer=it;feedback=""},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Введи ответ")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Text),shape=RoundedCornerShape(15.dp),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Plum,focusedLabelColor=Plum))
                                Button(onClick={
                                    if(answer.trim().replace(" ","").replace("°","").equals(exercise.answer,ignoreCase=true)) {
                                        if(selectedSubject !in completed){points+=10;onSavePoints(points);completed=completed+selectedSubject;onSaveCompleted(completed)}
                                        feedback="Верно! ${exercise.explanation} +10 баллов."
                                    } else feedback="Пока не совсем. ${exercise.hint}"
                                },modifier=Modifier.fillMaxWidth().height(50.dp),shape=RoundedCornerShape(15.dp),enabled=answer.isNotBlank(),colors=ButtonDefaults.buttonColors(containerColor=Plum)) { Text("Проверить ответ",fontWeight=FontWeight.SemiBold) }
                                if(feedback.isNotBlank()) {
                                    Surface(color=White,shape=RoundedCornerShape(14.dp)) {
                                        Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.Top) {
                                            Text(if(feedback.startsWith("Верно")) "✓" else "↗",fontSize=17.sp,color=if(feedback.startsWith("Верно")) Color(0xFF348568) else Plum,fontWeight=FontWeight.Bold)
                                            Spacer(Modifier.width(8.dp))
                                            Text(feedback,fontSize=12.sp,color=Ink,lineHeight=19.sp)
                                        }
                                    }
                                }
                                if(feedback.isNotBlank()) {
                                    Divider(color=Rose)
                                    Text("РЕАКЦИЯ СЕЙНЫ",fontSize=10.sp,fontWeight=FontWeight.Bold,color=Plum,letterSpacing=1.sp)
                                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                        Image(painter=painterResource(R.drawable.seina_cover),contentDescription="Сейна",modifier=Modifier.size(58.dp),contentScale=ContentScale.Fit)
                                        Column(Modifier.weight(1f)) {
                                            Text(if(feedback.startsWith("Верно")) "Сейна довольна твоим ответом" else "Сейна задумалась вместе с тобой",fontSize=13.sp,fontWeight=FontWeight.SemiBold,color=Ink)
                                            Text(if(feedback.startsWith("Верно")) "Отлично! Продолжим в том же духе." else "Посмотри на подсказку и попробуй ещё раз.",fontSize=11.sp,color=Muted)
                                        }
                                    }
                                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                        listOf("Обычная","Смущённая","Довольная").forEach { mood ->
                                            FilterChip(selected=previewMood==mood,onClick={previewMood=mood},label={Text(mood,fontSize=9.sp)})
                                        }
                                    }
                                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                        listOf("Игривость","Сердитая","Очень злая").forEach { mood ->
                                            FilterChip(selected=previewMood==mood,onClick={previewMood=mood},label={Text(mood,fontSize=9.sp)})
                                        }
                                    }
                                    Text("Важно: сейчас в проекте есть только одна полноценная картинка Сейны. Для разных выражений нужны исходные изображения — низкокачественный атлас больше не используется.",fontSize=10.sp,color=Muted,lineHeight=15.sp)
                                }
                                TextButton(onClick={page="Чат"},modifier=Modifier.align(Alignment.CenterHorizontally)) { Text("Не понял? Спроси Сейну") }
                            }
                        }
                    }
                }
                "Чат" -> {
                    item {
                        Card(colors=CardDefaults.cardColors(containerColor=Ink),shape=RoundedCornerShape(22.dp)) {
                            Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                                Image(painter=painterResource(R.drawable.seina_cover),contentDescription="Сейна",modifier=Modifier.size(82.dp),contentScale=ContentScale.Fit)
                                Column(Modifier.weight(1f)) {
                                    Text("Сейна",fontWeight=FontWeight.Bold,fontSize=18.sp,color=White)
                                    Text(if(aiState.ready) "Локальная модель подключена" else "Учебный чат • локальный режим",fontSize=12.sp,color=Color(0xFFE7DDE8))
                                    Text(if(aiState.busy) "Думаю…" else if(aiState.ready) "Все сообщения обрабатываются на телефоне" else "Импортируй .litertlm в настройках для ИИ",fontSize=10.sp,color=Color(0xFFD6C5D8))
                                }
                            }
                        }
                    }
                    items(chatLines) { line ->
                        val userLine=line.startsWith("Ты:")
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=if(userLine) Arrangement.End else Arrangement.Start) {
                            Surface(color=if(userLine) Plum else White,shape=RoundedCornerShape(18.dp),tonalElevation=1.dp) {
                                Text(line,Modifier.widthIn(max=300.dp).padding(13.dp),color=if(userLine) White else Ink,fontSize=14.sp,lineHeight=20.sp)
                            }
                        }
                    }
                    if(aiState.reply.isNotBlank()) item {
                        Surface(color=White,shape=RoundedCornerShape(18.dp)) { Text("Сейна: ${aiState.reply}",Modifier.fillMaxWidth().padding(13.dp),color=Ink,fontSize=14.sp,lineHeight=20.sp) }
                    }
                    aiState.error?.let { error -> item { Text("Ошибка модели: $error",color=Color(0xFFB34358),fontSize=12.sp) } }
                    item {
                        OutlinedTextField(value=chatInput,onValueChange={chatInput=it},modifier=Modifier.fillMaxWidth(),label={Text("Спроси о теме или задании")},shape=RoundedCornerShape(16.dp),minLines=2)
                        Button(onClick={
                            val q=chatInput.trim()
                            if(q.isNotBlank()) {
                                chatLines=chatLines+"Ты: $q"
                                if(aiState.ready) ai.send("Ты — Сейна, школьный репетитор для ученика 8 класса. Отвечай по-русски, доброжелательно и немного в стиле цундере, но без грубости. Объясняй пошагово, не выдумывай факты. Вопрос ученика: $q")
                                else chatLines=chatLines+"Сейна: Сейчас работает только учебный режим с заготовленными подсказками. Чтобы включить настоящие ответы ИИ офлайн, импортируй файл модели .litertlm в разделе «Профиль» → «Локальная модель»."
                                chatInput=""
                            }
                        },modifier=Modifier.fillMaxWidth(),enabled=chatInput.isNotBlank() && !aiState.busy,shape=RoundedCornerShape(14.dp)) { Text(if(aiState.busy) "Сейна думает…" else "Отправить") }
                        if(!aiState.ready) TextButton(onClick={page="Профиль"}) { Text("Подключить локальную модель") }
                    }
                }
                else -> {
                    item {
                        Card(colors=CardDefaults.cardColors(containerColor=Ink),shape=RoundedCornerShape(24.dp)) {
                            Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
                                Image(painter=painterResource(R.drawable.seina_cover),contentDescription="Сейна",modifier=Modifier.size(100.dp),contentScale=ContentScale.Fit)
                                Column(Modifier.weight(1f)) { Text("Твой профиль",fontSize=20.sp,fontWeight=FontWeight.Bold,color=White);Text("Занимайся в своём темпе.",fontSize=12.sp,color=Rose);Text("$points баллов • ${completed.size} предметов",fontSize=12.sp,color=Color(0xFFE7CDE2)) }
                            }
                        }
                    }
                    item { SectionHeader("Характер Сейны","") }
                    items(listOf("Цундере","Дружелюбная","Строгий преподаватель","Спокойная","Весёлая")) { option ->
                        Card(modifier=Modifier.fillMaxWidth().clickable{persona=option;onSavePersona(option)},colors=CardDefaults.cardColors(containerColor=if(persona==option) Rose else White),shape=RoundedCornerShape(16.dp)) {
                            Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically) { Text(option,Modifier.weight(1f),fontWeight=FontWeight.SemiBold,color=Ink);if(persona==option) Text("✓",color=Plum,fontWeight=FontWeight.Bold) }
                        }
                    }
                    item { SectionHeader("Локальная модель","") }
                    item {
                        Card(colors=CardDefaults.cardColors(containerColor=White),shape=RoundedCornerShape(22.dp)) {
                            Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Box(Modifier.size(42.dp).background(Rose,CircleShape),contentAlignment=Alignment.Center){Text("AI",fontWeight=FontWeight.Bold,color=Plum)}
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)){Text("ИИ прямо на телефоне",fontWeight=FontWeight.Bold,color=Ink);Text(if(aiState.ready) "Модель загружена" else "Модель не подключена",fontSize=12.sp,color=if(aiState.ready) Color(0xFF3F795E) else Muted)}
                                }
                                Text("Приложение не скачивает модель само и не отправляет сообщения в интернет. Выбери заранее сохранённый файл .litertlm — он будет скопирован в память приложения.",fontSize=13.sp,color=Muted,lineHeight=19.sp)
                                Button(onClick={launcher.launch(arrayOf("*/*"))},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp)){Text("Выбрать файл модели .litertlm")}
                                if(savedModel!=null) Text("Файл: ${File(savedModel).name}",fontSize=11.sp,color=Muted)
                                if(aiState.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                                aiState.error?.let { Text("Не удалось загрузить: $it",fontSize=12.sp,color=Color(0xFFB34358)) }
                                Text("Для первого запуска нужен совместимый файл LiteRT-LM. Размер может быть от сотен МБ до нескольких ГБ.",fontSize=11.sp,color=Muted)
                            }
                        }
                    }
                    item { Text("Версия приложения: 0.3 • Работа без аккаунта и без сети",fontSize=11.sp,color=Muted) }
                }
            }
        }
    }
}

@Composable private fun SectionHeader(title:String,action:String,onClick:()->Unit={}) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) { Text(title,Modifier.weight(1f),fontSize=18.sp,fontWeight=FontWeight.Bold,color=Ink);if(action.isNotBlank()) TextButton(onClick=onClick){Text(action,color=Plum)} }
}
@Composable private fun StatCard(value:String,label:String,modifier:Modifier=Modifier) {
    Card(modifier,colors=CardDefaults.cardColors(containerColor=White),shape=RoundedCornerShape(18.dp),elevation=CardDefaults.cardElevation(defaultElevation=2.dp)) { Column(Modifier.padding(13.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) { Text(value,fontSize=14.sp,fontWeight=FontWeight.Bold,color=Plum);Text(label,fontSize=10.sp,color=Muted) } }
}
@Composable private fun ActionTile(title:String,desc:String,mark:String,modifier:Modifier=Modifier,onClick:()->Unit) {
    Card(modifier.clickable(onClick=onClick),colors=CardDefaults.cardColors(containerColor=White),shape=RoundedCornerShape(22.dp),elevation=CardDefaults.cardElevation(defaultElevation=2.dp)) { Column(Modifier.padding(15.dp)) { Text(mark,fontSize=22.sp,color=Plum);Spacer(Modifier.height(8.dp));Text(title,fontWeight=FontWeight.Bold,color=Ink);Text(desc,fontSize=11.sp,color=Muted) } }
}
@Composable private fun SubjectTile(subject:Subject,compact:Boolean=false,done:Boolean=false,onClick:()->Unit) {
    Card(modifier=Modifier.fillMaxWidth().clickable(onClick=onClick),colors=CardDefaults.cardColors(containerColor=White),shape=RoundedCornerShape(21.dp),elevation=CardDefaults.cardElevation(defaultElevation=1.dp)) {
        Row(Modifier.padding(if(compact) 13.dp else 15.dp),verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(if(compact) 43.dp else 48.dp).background(subject.color,CircleShape),contentAlignment=Alignment.Center){Text(subject.mark,fontSize=20.sp,color=Plum,fontWeight=FontWeight.Bold)}
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)){Text(subject.name,fontSize=15.sp,fontWeight=FontWeight.Bold,color=Ink);Text(subject.subtitle,fontSize=11.sp,color=Muted)}
            Column(horizontalAlignment=Alignment.End) { if(done) Text("✓ Пройдено",fontSize=10.sp,color=Color(0xFF3F795E),fontWeight=FontWeight.Bold); Text("›",fontSize=26.sp,color=Plum) }
        }
    }
}
@Composable private fun TriangleDiagram() {
    Canvas(Modifier.fillMaxWidth().height(170.dp).background(Paper,RoundedCornerShape(16.dp)).padding(12.dp)) {
        val a=Offset(size.width*.5f,size.height*.12f);val b=Offset(size.width*.17f,size.height*.86f);val c=Offset(size.width*.83f,size.height*.86f)
        drawLine(Plum,a,b,4f);drawLine(Plum,a,c,4f);drawLine(Plum,b,c,4f)
        drawLine(Color(0xFFB28AAE),Offset(size.width*.31f,size.height*.48f),Offset(size.width*.69f,size.height*.48f),2f)
        drawContext.canvas.nativeCanvas.apply {
            val p=android.graphics.Paint().apply{color=android.graphics.Color.DKGRAY;textSize=32f;isAntiAlias=true}
            drawText("A",a.x+7,a.y,p);drawText("B",b.x-26,b.y+28,p);drawText("C",c.x+7,c.y+28,p)
            p.color=android.graphics.Color.rgb(118,85,111);p.textSize=25f
            drawText("40°",a.x-18,a.y+48,p);drawText("?",b.x+10,b.y-8,p)
        }
    }
}
private suspend fun withContextMain(block:()->Unit) {
    kotlinx.coroutines.withContext(Dispatchers.Main) { block() }
}
