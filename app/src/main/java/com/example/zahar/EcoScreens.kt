package com.example.zahar

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val EcoGreenDark = Color(0xFF1B5E20)
val EcoGreenPrimary = Color(0xFF2E7D32)
val EcoGreenLight = Color(0xFFE8F5E9)
val OceanBlue = Color(0xFF0288D1)

// 1. ЭКРАН ВХОДА / РЕГИСТРАЦИИ (Валидация)
@Composable
fun LoginScreen(onRegister: (String) -> Unit) {
    var nameInput by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EcoGreenLight)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Public,
            contentDescription = null,
            tint = EcoGreenPrimary,
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Эко-Кликер", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = EcoGreenDark)
        Text("Спаси планету одним касанием!", fontSize = 16.sp, color = Color.DarkGray)
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = nameInput,
            onValueChange = {
                nameInput = it
                showError = false
            },
            label = { Text("Введите имя эко-активиста") },
            isError = showError,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (showError) {
            Text("Имя не может быть пустым!", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (nameInput.trim().isEmpty()) showError = true
                else onRegister(nameInput)
            },
            colors = ButtonDefaults.buttonColors(containerColor = EcoGreenPrimary),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Начать игру", fontSize = 18.sp)
        }
    }
}

// 2. ГЛАВНЫЙ ЭКРАН (ИГРА)
@Composable
fun GameScreen(
    vm: GameViewModel,
    onOpenProfile: () -> Unit,
    onOpenDaily: () -> Unit
) {
    var tapped by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (tapped) 0.92f else 1f, label = "tapScale")

    LaunchedEffect(tapped) {
        if (tapped) {
            kotlinx.coroutines.delay(80)
            tapped = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EcoGreenLight)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Верхняя плашка с листьями и восстановлением
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Eco, contentDescription = null, tint = EcoGreenPrimary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Листья: ${vm.leaves}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EcoGreenDark)
                    }
                    Text("+${vm.incomePerSec}/сек", fontSize = 14.sp, color = EcoGreenPrimary, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Восстановление: ${vm.restorationPercent}% (Уровень ${vm.ecoLevel})", fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { vm.restorationPercent / 100f },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                    color = EcoGreenPrimary
                )
            }
        }

        // Данные из внешнего API
        Spacer(modifier = Modifier.height(8.dp))
        Text(vm.ecoWeatherInfo, fontSize = 12.sp, color = Color.DarkGray)

        // Правые кнопки: Профиль и Ежедневный заход (как на скетче)
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FilledIconButton(
                    onClick = onOpenProfile,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = EcoGreenPrimary)
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Профиль")
                }
                Text("Профиль", fontSize = 11.sp)
                Spacer(modifier = Modifier.height(8.dp))
                FilledIconButton(
                    onClick = onOpenDaily,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFFFFA000))
                ) {
                    Icon(Icons.Default.CardGiftcard, contentDescription = "Ежедневный заход")
                }
                Text("Награда", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Интерактивная планета
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(230.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF4CAF50), OceanBlue)
                    )
                )
                .clickable {
                    tapped = true
                    vm.onPlanetTap()
                }
        ) {
            Icon(
                imageVector = Icons.Default.Public,
                contentDescription = "Планета",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(190.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("Жми на планету, чтобы собирать листья!", color = EcoGreenDark, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.weight(1f))
    }
}

// 3. ЭКРАН БУСТОВ (МАГАЗИН + ПОИСК И ФИЛЬТР)
@Composable
fun BoostsScreen(vm: GameViewModel) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EcoGreenLight)
            .padding(16.dp)
    ) {
        Text("Бусты", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = EcoGreenDark)
        Text("Листья: ${vm.leaves}  |  Доход: +${vm.incomePerSec}/сек", fontSize = 16.sp, color = EcoGreenPrimary)
        Spacer(modifier = Modifier.height(12.dp))

        // Поиск и фильтрация
        OutlinedTextField(
            value = vm.searchQuery,
            onValueChange = { vm.searchQuery = it },
            placeholder = { Text("Поиск улучшения...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Checkbox(checked = vm.onlyAffordable, onCheckedChange = { vm.onlyAffordable = it })
            Text("Только доступные по цене")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vm.filteredBoosts) { boost ->
                val canBuy = vm.leaves >= boost.currentCost
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${boost.name} (ур. ${boost.count})", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text("+${boost.incomePerSec} листьев/сек", color = EcoGreenPrimary, fontSize = 14.sp)
                        }
                        Button(
                            onClick = {
                                if (!vm.buyBoost(boost)) {
                                    Toast.makeText(context, "Недостаточно листьев!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = canBuy,
                            colors = ButtonDefaults.buttonColors(containerColor = EcoGreenPrimary)
                        ) {
                            Text("${boost.currentCost} 🍃")
                        }
                    }
                }
            }
        }
    }
}

// 4. ЭКРАН ЗАДАНИЙ
@Composable
fun QuestsScreen(vm: GameViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EcoGreenLight)
            .padding(16.dp)
    ) {
        Text("Задания", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = EcoGreenDark)
        Text("Листья: ${vm.leaves}", fontSize = 16.sp, color = EcoGreenPrimary)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(vm.quests) { quest ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(quest.title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(quest.description, fontSize = 13.sp, color = Color.Gray)
                            Text("Награда: +${quest.reward} 🍃", color = EcoGreenPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = { vm.completeQuest(quest) },
                            enabled = !quest.isCompleted,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (quest.isCompleted) Color.Gray else EcoGreenPrimary
                            )
                        ) {
                            Text(if (quest.isCompleted) "Готово" else "Забрать")
                        }
                    }
                }
            }
        }
    }
}

// 5. ЭКРАН ПРОФИЛЯ (по эскизу)
@Composable
fun ProfileScreen(vm: GameViewModel, onBack: () -> Unit, onOpenLeaderboard: () -> Unit) {
    val myRank = vm.getLeaderboard().find { it.isCurrentUser }?.rank ?: 10259

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EcoGreenLight)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
            }
            Text("Профиль", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EcoGreenDark)
        }

        Spacer(modifier = Modifier.height(16.dp))
        // Аватар Эко-активиста
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(120.dp).clip(CircleShape).background(EcoGreenPrimary)
        ) {
            Icon(Icons.Default.Eco, contentDescription = null, tint = Color.White, modifier = Modifier.size(70.dp))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(vm.playerName.ifEmpty { "Эко-активист" }, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("${vm.ecoLevel} уровень", fontSize = 16.sp, color = EcoGreenPrimary)

        Spacer(modifier = Modifier.height(24.dp))
        // Таблица статистики как на 3-м фото
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                StatRow("Всего натапано", "${vm.totalTapped}")
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                StatRow("Доход в сек", "+${vm.incomePerSec}/сек")
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                StatRow("Место в рейтинге", "#$myRank")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onOpenLeaderboard,
            colors = ButtonDefaults.buttonColors(containerColor = EcoGreenPrimary),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Default.Leaderboard, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Открыть таблицу рейтинга")
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 16.sp, color = Color.DarkGray)
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EcoGreenDark)
    }
}

// 6. ЭКРАН ЕЖЕДНЕВНОГО ЗАХОДА И РЕЙТИНГА
@Composable
fun DailyBonusScreen(vm: GameViewModel, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(EcoGreenLight).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
            Text("Ежедневный заход", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(40.dp))
        Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color(0xFFFFA000), modifier = Modifier.size(100.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("Ежедневный эко-бонус!", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Заходи каждый день и получай 1500 листьев", textAlign = TextAlign.Center, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { vm.claimDailyReward() },
            enabled = !vm.dailyClaimed,
            colors = ButtonDefaults.buttonColors(containerColor = EcoGreenPrimary),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(if (vm.dailyClaimed) "Награда получена сегодня" else "Забрать 1500 листьев")
        }
    }
}

@Composable
fun LeaderboardScreen(vm: GameViewModel, onBack: () -> Unit) {
    val players = vm.getLeaderboard()
    Column(modifier = Modifier.fillMaxSize().background(EcoGreenLight).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
            Text("Рейтинг Эко-активистов", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(players) { player ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (player.isCurrentUser) Color(0xFFC8E6C9) else Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("#${player.rank}  ${player.name}", fontWeight = FontWeight.Bold)
                        Text("${player.totalLeaves} 🍃", color = EcoGreenDark)
                    }
                }
            }
        }
    }
}
