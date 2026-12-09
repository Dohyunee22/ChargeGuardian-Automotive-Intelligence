package com.chargeguardian.mobile

import android.content.Intent
import android.net.Uri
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chargeguardian.core.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale

private val Dark=darkColorScheme(primary=Color(0xFF9DE5CB),onPrimary=Color(0xFF10251E),background=Color(0xFF101B20),surface=Color(0xFF1C2C32),onSurface=Color.White,onBackground=Color.White)
private val White=lightColorScheme(primary=Color(0xFF14594F),onPrimary=Color.White,background=Color(0xFFF5F3ED),surface=Color.White,onSurface=Color(0xFF182A2D),onBackground=Color(0xFF182A2D))
private val Contrast=darkColorScheme(primary=Color(0xFFFFE000),onPrimary=Color.Black,background=Color.Black,surface=Color(0xFF151515),onSurface=Color.White,onBackground=Color.White)
private fun fmt(n:Double)=String.format(Locale.ROOT,"%.1f",n)
class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge();setContent{MobileLab()}}
}
@Composable private fun Panel(title:String, content:@Composable ColumnScope.()->Unit){
    Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){
        Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
            Text(title,color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold,fontSize=14.sp);content()
        }
    }
}
@Composable private fun Field(label:String,value:String,onChange:(String)->Unit){
    OutlinedTextField(value=value,onValueChange={if(it.length<=24)onChange(it)},label={Text(label)},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),modifier=Modifier.fillMaxWidth())
}
@Composable private fun MobileLab(){
    var soc by rememberSaveable{mutableStateOf("32")};var capacity by rememberSaveable{mutableStateOf("60")};var efficiency by rememberSaveable{mutableStateOf("5")};var reserve by rememberSaveable{mutableStateOf("10")};var multiplier by rememberSaveable{mutableStateOf("1")}
    var plugName by rememberSaveable{mutableStateOf(Plug.CCS1.name)}; val plug=Plug.values().firstOrNull{it.name==plugName}?:Plug.CCS1
    var eventName by rememberSaveable{mutableStateOf(Event.NORMAL.name)}; val event=Event.values().firstOrNull{it.name==eventName}?:Event.NORMAL
    var theme by rememberSaveable{mutableStateOf(0)}; var tab by rememberSaveable{mutableStateOf(0)}
    val input=MobileInput(soc,capacity,efficiency,reserve,multiplier,plug)
    val v=remember(input){input.vehicle()}
    MaterialTheme(colorScheme=when(theme){1->White;2->Contrast;else->Dark}){
        Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background){
            Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
                Text("C H A R G E G U A R D I A N",color=MaterialTheme.colorScheme.primary,fontSize=12.sp,fontWeight=FontWeight.Bold)
                Text("Connected Intelligence",fontSize=29.sp,fontWeight=FontWeight.Bold)
                Text("MOBILE LAB  /  R4",letterSpacing=2.sp,fontSize=12.sp)
                Text("정차 상태에서 사용하는 연구용 앱입니다. 차량 입력은 수동 가정값이며 실제 운행·충전 가능성을 보장하지 않습니다.",fontSize=13.sp)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    listOf("차량 입력","시뮬레이션","충전소 검색").forEachIndexed{i,name->FilterChip(selected=tab==i,onClick={tab=i},label={Text(name,fontSize=11.sp)},modifier=Modifier.weight(1f).heightIn(min=48.dp))}
                }
                when(tab){
                    0->{Panel("01  차량 설정 · 수동 입력"){
                        Field("배터리 잔량 (%)",soc){soc=it};Field("사용 가능 배터리 용량 (kWh)",capacity){capacity=it};Field("가정 전비 (km/kWh)",efficiency){efficiency=it};Field("시뮬레이션 최소 잔량 (%)",reserve){reserve=it};Field("가상 소비량 배수 (1~3)",multiplier){multiplier=it}
                        Text("충전 커넥터",fontWeight=FontWeight.SemiBold)
                        Plug.values().forEach{p->FilterChip(selected=plug==p,onClick={plugName=p.name},label={Text(p.label)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp))}
                        if(v==null) Text("입력값 확인: 잔량·최소 잔량 0~100, 용량 1~300, 전비 0.1~30, 배수 1~3. 소수점은 . 을 사용하세요.",color=MaterialTheme.colorScheme.error)
                        else Text("입력값 검증 완료 · 실제 차량과 자동 연결되지 않음",color=MaterialTheme.colorScheme.primary)
                        Button(onClick={tab=1},enabled=v!=null,modifier=Modifier.fillMaxWidth()){Text("가상 상황 시뮬레이션")}
                        OutlinedButton(onClick={tab=2},modifier=Modifier.fillMaxWidth()){Text("선택 규격으로 충전소 정보 검색")}
                    }}
                    1->{Panel("02  OFFLINE SIMULATION"){
                        Text("가상 배터리 ${v?.let{fmt(it.soc)}?:"—"}%",fontSize=30.sp,fontWeight=FontWeight.Bold)
                        if(v!=null) LinearProgressIndicator(progress={ (v.soc/100).toFloat() },modifier=Modifier.fillMaxWidth().height(8.dp))
                        Text("실제 충전소·도로 정보와 연결되지 않는 고정 실험 데이터")
                        Event.values().forEach{e->FilterChip(selected=event==e,onClick={eventName=e.name},label={Text(e.title)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp))}
                    }
                    R4SimulationPanel(input,event)
                    }
                    2->OnlinePanel(plug)
                }
                Panel("DISPLAY") { Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("Dark","White","Contrast").forEachIndexed{i,t->FilterChip(selected=theme==i,onClick={theme=i},label={Text(t,fontSize=12.sp)},modifier=Modifier.weight(1f))}} }
                Text("Android mobile · independent research prototype",fontSize=11.sp)
            }
        }
    }
}
/** Local review only; no navigation, charging or vehicle dispatch. State resets on any input change. */
@Composable private fun R4SimulationPanel(input:MobileInput,event:Event){
    var extra by rememberSaveable{mutableStateOf("20")};var wait by rememberSaveable{mutableStateOf("10")};var idle by rememberSaveable{mutableStateOf("1.5")};var strict by rememberSaveable{mutableStateOf(true)}
    val model=MobileR4Input(input,event,extra,wait,idle,strict)
    val valid=remember(model){model.review(1)!=null}
    var state by remember(model){mutableStateOf(ReviewState())}
    val active=state.input!=null && state.event in setOf(ReviewEvent.APPLIED,ReviewEvent.DUPLICATE,ReviewEvent.PREVIEWED,ReviewEvent.ACKNOWLEDGED)
    fun now()=SystemClock.elapsedRealtime()/1000L
    LaunchedEffect(state.input?.revision,state.acceptedAt,active){
        while(active){delay(1000);state=ReviewSession.tick(state,now());if(state.event==ReviewEvent.EXPIRED)break}
    }
    Panel("03  R4 · ENERGY STRESS"){
        Field("추가 주행 소비 (%)",extra){extra=it};Field("실패 후 대기 (분)",wait){wait=it};Field("대기 소비 (kW)",idle){idle=it}
        Row { Checkbox(checked=strict,onCheckedChange={strict=it});Text("대체 경로 필수",modifier=Modifier.padding(top=14.dp)) }
        Text("가상 정책 · 추가 소비 0~100%, 대기 0~120분, 0~10 kW. 운행 판단에는 사용하지 않습니다.",fontSize=12.sp)
        Button(enabled=valid,onClick={val next=(state.input?.revision?:0)+1;model.review(next)?.let{state=ReviewSession.accept(state,it,now())}},modifier=Modifier.fillMaxWidth()){Text("Kotlin 엔진 평가")}
        if(!valid)Text("입력 범위를 확인하세요.",color=MaterialTheme.colorScheme.error)
    }
    Panel("04  DECISION / REVIEW"){
        val r=state.result
        Text(if(state.input==null)"새 입력 · 평가 대기" else "${state.event.name} / ${r?.decision?.name?:"—"}",fontWeight=FontWeight.Bold)
        if(!active && state.input!=null)Text("검토 무효화 · 다시 평가하세요",color=MaterialTheme.colorScheme.error)
        if(r!=null && active){
            Text(r.reason,fontSize=12.sp)
            r.choices.forEach{c->
                HorizontalDivider();Text("Station ${c.id} · ${c.risk}",fontWeight=FontWeight.Bold,fontSize=20.sp)
                Text("명목 ${fmt(c.nominalArrival)}% / 스트레스 ${fmt(c.stressedArrival)}%")
                LinearProgressIndicator(progress={ (c.stressedArrival/100).toFloat().coerceIn(0f,1f) },modifier=Modifier.fillMaxWidth())
                Text(c.backupId?.let{"대체 $it · ${fmt(c.backupArrival!!)}% · 누적 ${c.backupTotalMinutes}분"}?:"대체 후보 없음")
            }
            r.excluded.forEach{(id,reason)->Text("$id · $reason",fontSize=12.sp)}
            val c=r.primary
            if(c!=null && r.decision==Decision.PROPOSED && !state.acknowledged){
                Button(onClick={state=ReviewSession.preview(state,state.input!!.revision,c.id,now())},enabled=state.token==null,modifier=Modifier.fillMaxWidth()){Text("가상 추천 검토")}
                val token=state.token
                OutlinedButton(onClick={if(token!=null)state=ReviewSession.acknowledge(state,token,now())},enabled=token!=null,modifier=Modifier.fillMaxWidth()){Text("검토 확인 (ACK)")}
            }
            if(state.acknowledged)Text("검토 확인 완료 · 실제 차량 명령 없음",color=MaterialTheme.colorScheme.primary)
        }
        Text("검토 유효기간 30초 · 입력 변경 시 초기화 · ACK는 사용자 확인만 의미",fontSize=12.sp)
    }
}
@Composable private fun OnlinePanel(plug:Plug){
    var regionName by rememberSaveable{mutableStateOf(Region.SEOUL.name)};val region=Region.values().firstOrNull{it.name==regionName}?:Region.SEOUL
    // Requests are not restored or auto-fired. Leaving the tab or changing region cancels the UI scope.
    var request by remember(region){mutableIntStateOf(0)}
    var directory by remember(region){mutableStateOf<Directory?>(null)};var weather by remember(region){mutableStateOf<Weather?>(null)}
    var busy by remember(region){mutableStateOf(false)};var message by remember(region){mutableStateOf("")};var weatherMessage by remember(region){mutableStateOf("")};var onlyReported by rememberSaveable{mutableStateOf(false)}
    val context=LocalContext.current
    LaunchedEffect(region,request){
        if(request>0){busy=true;directory=null;weather=null;message="";weatherMessage=""
            try { directory=withContext(Dispatchers.IO){OnlineDirectory.stations(region)} }
            catch(e:CancellationException){throw e}catch(e:Exception){message="충전소 조회 실패 · 네트워크 또는 제공자 상태를 확인하세요."}
            try { weather=withContext(Dispatchers.IO){OnlineDirectory.weather(region)} }
            catch(e:CancellationException){throw e}catch(e:Exception){weatherMessage="기상 모델 조회 실패"}
            finally {busy=false}
        }
    }
    Panel("04  CONNECTED DIRECTORY"){
        Text("선택한 시청 주변 2 km의 지도 등록 시설을 조회합니다. 현재 위치·차량 입력값은 전송하지 않습니다. 요청 시 지역 기준 좌표와 일반 네트워크 정보가 외부 제공자에게 전달됩니다.")
        Region.values().forEach{r->FilterChip(selected=region==r,onClick={regionName=r.name},label={Text(r.label)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp))}
        Button(onClick={if(!busy){busy=true;request++}},enabled=!busy,modifier=Modifier.fillMaxWidth()){Text(if(busy)"조회 중…" else "지도 등록 충전소 및 기상 정보 조회")}
        if(message.isNotEmpty())Text(message,color=MaterialTheme.colorScheme.error)
        Text("선택 규격: ${plug.label}",fontWeight=FontWeight.Bold)
        Text("지도 데이터에는 현재 충전 상태·실제 이용 가능 여부가 포함되지 않습니다. 커넥터 미등록은 호환 불가가 아니라 미확인입니다.",fontSize=12.sp)
        Row { Checkbox(checked=onlyReported,onCheckedChange={onlyReported=it});Text("선택 규격 등록 시설만 보기",modifier=Modifier.padding(top=14.dp),fontSize=13.sp) }
        directory?.let{data->
            Text("지도 조회 시각(UTC): ${data.fetchedAt}",fontSize=11.sp);Text("지도 DB 기준: ${data.databaseAt?:"미확인"}",fontSize=11.sp)
            val shown=data.entries.filter{!onlyReported||connectorMatch(it.tags,plug)==Match.REPORTED}
            Text("표시 ${shown.size} / 반환 ${data.entries.size}개 · 최대 150개",color=MaterialTheme.colorScheme.primary)
            if(shown.isEmpty())Text("반환된 목록에서 해당 조건을 찾지 못했습니다. 실제 시설이 없다는 뜻은 아닙니다.")
            shown.forEach{entry->HorizontalDivider();Text(entry.name,fontWeight=FontWeight.Bold);Text(when(connectorMatch(entry.tags,plug)){Match.REPORTED->"선택 규격 지도에 등록됨 (현장 확인 필요)";Match.NOT_REPORTED->"선택 규격 없음으로 등록됨";Match.UNKNOWN->"선택 규격 미확인"},fontSize=12.sp);Text("운영자 ${entry.operator?:"미등록"} · 접근 ${entry.access?:"미확인"}",fontSize=12.sp);Text("운영시간 ${entry.hours?:"미확인"} · 가용성 미확인",fontSize=12.sp);Text("주소 ${entry.address?:"미등록"}",fontSize=12.sp);OutlinedButton(onClick={try{context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://www.openstreetmap.org/${entry.id}")))}catch(_:Exception){message="지도 브라우저를 열 수 없습니다."}},modifier=Modifier.fillMaxWidth()){Text("지도 등록 정보 보기")}}
        }
        Text("지도 출처: © OpenStreetMap contributors · ODbL",fontSize=11.sp)
        var openError by remember{mutableStateOf(false)}
        OutlinedButton(onClick={try{context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://ev.or.kr/nportal/monitor/evMap.do?p_etc=Y")));openError=false}catch(e:Exception){openError=true}},modifier=Modifier.fillMaxWidth()){Text("공식 충전소 지도에서 운영 상태 확인")}
        if(openError)Text("브라우저를 열 수 없습니다.",color=MaterialTheme.colorScheme.error)
    }
    Panel("05  REGION WEATHER"){
        weather?.let{w->Text("${fmt(w.temperature)}°C",fontSize=30.sp,fontWeight=FontWeight.Bold);Text("풍속 ${fmt(w.wind)} km/h · 강수 ${fmt(w.precipitation)} mm");Text("모델 기준 시각: ${w.modelTime} KST",fontSize=12.sp)}?:Text(weatherMessage.ifEmpty{"조회 전 · 모델 데이터"})
        Text("Open-Meteo · 지역 기상 모델값. 소비량 배수에 자동 반영하지 않습니다.",fontSize=12.sp)
    }
}
