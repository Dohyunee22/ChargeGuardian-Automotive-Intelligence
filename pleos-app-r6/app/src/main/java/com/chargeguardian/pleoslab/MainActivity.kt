package com.chargeguardian.pleoslab

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chargeguardian.core.*
import kotlinx.coroutines.delay
import java.util.Locale

private val Dark = darkColorScheme(primary=Color(0xFF9DE5CB), onPrimary=Color(0xFF10251E), background=Color(0xFF101B20), surface=Color(0xFF1C2C32), onSurface=Color.White, onBackground=Color.White)
private val White = lightColorScheme(primary=Color(0xFF14594F), onPrimary=Color.White, background=Color(0xFFF5F3ED), surface=Color.White, onSurface=Color(0xFF182A2D), onBackground=Color(0xFF182A2D))
private val Contrast = darkColorScheme(primary=Color(0xFFFFE000), onPrimary=Color.Black, background=Color.Black, surface=Color(0xFF151515), onSurface=Color.White, onBackground=Color.White)
private fun fmt(value: Double) = String.format(Locale.ROOT, "%.1f", value)
private fun now() = SystemClock.elapsedRealtime() / 1000L

class MainActivity : ComponentActivity() {
    private var epoch by mutableStateOf(0L)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { key(epoch) { Lab() } }
    }
    override fun onStop() { epoch++; super.onStop() }
}

@Composable private fun Panel(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(18.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text(title, fontWeight=FontWeight.Bold, letterSpacing=1.sp, color=MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable private fun Field(label: String, value: String, change: (String)->Unit) {
    OutlinedTextField(value=value, onValueChange={ if(it.length<=24) change(it) }, label={Text(label)}, singleLine=true,
        keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal), modifier=Modifier.fillMaxWidth())
}

@Composable private fun <T> Choice(label: String, value: T, choices: List<T>, title: (T)->String, change: (T)->Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick={expanded=true}, modifier=Modifier.fillMaxWidth().heightIn(min=56.dp)) { Text("$label · ${title(value)}") }
        DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) {
            choices.forEach { item -> DropdownMenuItem(text={Text(title(item))},onClick={expanded=false;change(item)}) }
        }
    }
}

@Composable private fun Lab() {
    var bench by remember { mutableStateOf(Bench()) }
    var theme by remember { mutableStateOf(0) }
    var page by remember { mutableStateOf(0) }
    val m=bench.model
    val active=bench.active
    LaunchedEffect(bench.revision, active) {
        while (active) { delay(250); bench=bench.tick(now()); if(!bench.active) break }
    }
    MaterialTheme(colorScheme=when(theme){1->White;2->Contrast;else->Dark}) {
        Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background) {
            BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
                val wide=maxWidth>=760.dp
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(if(wide)24.dp else 16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                    Text("CHARGEGUARDIAN / PLEOS LAB",fontWeight=FontWeight.Bold,letterSpacing=2.sp,color=MaterialTheme.colorScheme.primary)
                    Text("Energy Research Console",fontSize=if(wide)34.sp else 27.sp,fontWeight=FontWeight.Bold)
                    Text("OFFLINE FIXTURES ONLY · EMULATOR RESEARCH · 실제 차량 연결 및 제어 없음",fontSize=13.sp)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically) {
                        listOf("Dark","White","Contrast").forEachIndexed { i,t -> FilterChip(selected=theme==i,onClick={theme=i},label={Text(t)},modifier=Modifier.weight(1f).heightIn(min=48.dp)) }
                    }
                    Panel("00 / LAB ACCESS") {
                        Text(if(bench.enabled)"가상 실험 활성 · 실제 정차 상태를 감지하지 않음" else "실험 잠금 · 에뮬레이터에서만 사용")
                        Button(onClick={bench=bench.enable(!bench.enabled);page=0},modifier=Modifier.fillMaxWidth().heightIn(min=56.dp)) { Text(if(bench.enabled)"실험 종료 / 결과 폐기" else "오프라인 실험 시작") }
                    }
                    if(bench.enabled) {
                        if(wide) {
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(16.dp),verticalAlignment=Alignment.Top) {
                                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(12.dp)) { Inputs(m){bench=bench.change(it)} }
                                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(12.dp)) { ResultPanel(bench,{bench=bench.evaluate(now())},{bench=bench.preview(now())},{bench=bench.ack(now())}) }
                            }
                        } else {
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                listOf("Fixture inputs","Review results").forEachIndexed { i,t -> FilterChip(selected=page==i,onClick={page=i},label={Text(t)},modifier=Modifier.weight(1f).heightIn(min=48.dp)) }
                            }
                            if(page==0) Inputs(m){bench=bench.change(it)}
                            else ResultPanel(bench,{bench=bench.evaluate(now())},{bench=bench.preview(now())},{bench=bench.ack(now())})
                        }
                    }
                    Text("R6 prototype · same R5 Kotlin engine · no Pleos SDK / no network / no live vehicle data",fontSize=12.sp)
                }
            }
        }
    }
}

@Composable private fun Inputs(m:MobileR4Input,change:(MobileR4Input)->Unit) {
    val v=m.vehicle
    Panel("01 / SYNTHETIC INPUT") {
        Field("SoC (%)",v.soc){change(m.copy(vehicle=v.copy(soc=it)))}
        Field("Capacity (kWh)",v.capacity){change(m.copy(vehicle=v.copy(capacity=it)))}
        Field("Efficiency (km/kWh)",v.efficiency){change(m.copy(vehicle=v.copy(efficiency=it)))}
        Field("Reserve (%)",v.reserve){change(m.copy(vehicle=v.copy(reserve=it)))}
        Field("Consumption factor",v.multiplier){change(m.copy(vehicle=v.copy(multiplier=it)))}
        Choice("Connector",v.plug,Plug.values().toList(),{it.name}){change(m.copy(vehicle=v.copy(plug=it)))}
        Choice("Fixture",m.event,Event.values().toList(),{it.title}){change(m.copy(event=it))}
    }
    Panel("02 / STRESS POLICY") {
        Field("Extra consumption (%)",m.extra){change(m.copy(extra=it))}
        Field("Wait (min)",m.wait){change(m.copy(wait=it))}
        Field("Idle (kW)",m.idle){change(m.copy(idle=it))}
        Row(verticalAlignment=Alignment.CenterVertically){Checkbox(checked=m.strict,onCheckedChange={change(m.copy(strict=it))});Text("Require fixture fallback")}
        if(m.review(1)==null)Text("Invalid input · evaluation unavailable",color=MaterialTheme.colorScheme.error)
        Text("입력 변경 시 기존 결과 및 확인 토큰 폐기",fontSize=12.sp)
    }
}

@Composable private fun ResultPanel(b:Bench,evaluate:()->Unit,preview:()->Unit,ack:()->Unit) {
    val v=b.model.vehicle.vehicle()
    val r=b.review.result
    Panel("03 / BATTERY MODEL") {
        Text(v?.let{"${fmt(it.soc)}%"}?:"—",fontSize=48.sp,fontWeight=FontWeight.Bold)
        if(v!=null)LinearProgressIndicator(progress={(v.soc/100).toFloat()},modifier=Modifier.fillMaxWidth().height(10.dp))
        Text("Synthetic assumptions only · not vehicle telemetry")
        Button(onClick=evaluate,enabled=b.enabled && b.model.review(1)!=null,modifier=Modifier.fillMaxWidth().heightIn(min=56.dp)){Text("Evaluate fixture")}
    }
    Panel("04 / DECISION & REVIEW") {
        Text(if(b.review.input==null)"NOT EVALUATED" else "${b.review.event.name} / ${if(b.active)r?.decision?.name?:"—" else "INVALIDATED"}",fontWeight=FontWeight.Bold,fontSize=20.sp)
        if(b.active && r!=null) {
            Text(r.reason,fontSize=13.sp)
            Text("Revision ${b.revision} · ${maxOf(0L,ReviewSession.TTL-(b.review.lastTick-b.review.acceptedAt))}s remaining")
            r.choices.forEach { c ->
                HorizontalDivider()
                Text("Fixture ${c.id} · ${c.risk}",fontSize=21.sp,fontWeight=FontWeight.Bold)
                Text("Nominal ${fmt(c.nominalArrival)}% / stress ${fmt(c.stressedArrival)}%")
                LinearProgressIndicator(progress={(c.stressedArrival/100).toFloat().coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth())
                Text(c.backupId?.let{"Fallback fixture $it · ${c.backupArrival?.let(::fmt)?:"—"}%"}?:"No fixture fallback")
            }
            if(r.excluded.isNotEmpty()){Text("Excluded fixtures",fontWeight=FontWeight.Bold);r.excluded.forEach{(id,reason)->Text("$id · $reason",fontSize=13.sp)}}
            if(r.decision==Decision.PROPOSED && !b.review.acknowledged){
                Button(onClick=preview,enabled=b.review.token==null,modifier=Modifier.fillMaxWidth().heightIn(min=56.dp)){Text("Preview fixture")}
                OutlinedButton(onClick=ack,enabled=b.review.token!=null,modifier=Modifier.fillMaxWidth().heightIn(min=56.dp)){Text("Acknowledge review")}
            }
            if(b.review.acknowledged)Text("ACK · local review only",color=MaterialTheme.colorScheme.primary)
        } else if(b.review.input!=null) Text("Result expired or invalidated. Evaluate again.")
        Text("30초 검토 창 · 실제 주행 및 충전 판단에 사용하지 마세요.",fontSize=12.sp)
    }
}
