package com.chargeguardian.core
import kotlin.math.abs
import kotlin.random.Random

object RobustChecks {
    @JvmStatic fun main(args:Array<String>) {
        var groups=0
        fun test(name:String,block:()->Unit){block();groups++;println("PASS: $name")}
        fun close(a:Double,b:Double)=check(abs(a-b)<1e-8){"$a != $b"}
        val s=MockProvider.get(32.0,Event.NORMAL); val p=StressPolicy(); val r=RobustEngine.evaluate(s,p)
        test("independent energy calculation: travel and idle kWh") {
            val a=r.choices.first{it.id=="A"}; close(a.nominalArrival,26.0);close(a.stressedArrival,24.8)
            check(a.backupId=="B"); close(a.backupArrival!!,32-(18.0/5*1.2+1.5*10/60+12.0/5*1.2)/60*100);check(a.backupTotalMinutes==47)
        }
        test("direct reserve versus fallback reserve") { val x=MockProvider.get(19.0,Event.NORMAL);check(Engine.evaluate(x).primary!=null);check(RobustEngine.evaluate(x,p).decision==Decision.BLOCKED) }
        test("no fallback is blocked by default; optional degraded never previewed") { val x=MockProvider.get(32.0,Event.NO_FALLBACK);check(RobustEngine.evaluate(x,p).decision==Decision.BLOCKED);check(RobustEngine.evaluate(x,p.copy(requireFallback=false)).decision==Decision.DEGRADED) }
        test("wait changes operating-window decision") { val x=s.copy(stations=s.stations.map{if(it.id=="B")it.copy(closesInMinutes=42) else it}); check(Engine.evaluate(x).ranked.first{it.station.id=="A"}.fallback!=null);check(RobustEngine.evaluate(x,p).choices.none{it.id=="A"}) }
        test("freshness tightened") { check(RobustEngine.evaluate(s,p.copy(maxObservationAgeSeconds=119)).decision==Decision.BLOCKED) }
        test("invalid policy and stress bounds") { for(b in listOf(p.copy(idleKw=Double.NaN),p.copy(waitMinutes=-1),p.copy(extraPercent=101),p.copy(maxObservationAgeSeconds=-1)))check(RobustEngine.evaluate(s,b).decision==Decision.BLOCKED);check(RobustEngine.evaluate(s.copy(vehicle=s.vehicle!!.copy(multiplier=3.0)),p).decision==Decision.BLOCKED) }
        test("provider faults never proposed") { for(e in listOf(Event.OFFLINE,Event.MISSING,Event.NO_LOCATION))check(RobustEngine.evaluate(MockProvider.get(100.0,e),p).decision==Decision.BLOCKED);check(RobustEngine.evaluate(s.copy(source="LIVE"),p).decision==Decision.BLOCKED) }
        test("identity and malformed leg rejected") { for(x in listOf(s.copy(stations=s.stations+s.stations[0]),s.copy(legs=s.legs+Leg("A","B",3.0)),s.copy(legs=listOf(Leg("A","B",Double.NaN)))))check(RobustEngine.evaluate(x,p).decision==Decision.BLOCKED) }
        test("asymmetric directed fallback") { val x=s.copy(legs=listOf(Leg("B","A",12.0)));check(RobustEngine.evaluate(x,p).primary?.id=="B") }
        test("zero-stress parity for fallback fields") { val base=Engine.evaluate(s);val rr=RobustEngine.evaluate(s,StressPolicy(0,0,0.0,requireFallback=false));check(rr.choices.map{it.id}==base.ranked.map{it.station.id}); for(c in rr.choices){val b=base.ranked.first{it.station.id==c.id};close(c.stressedArrival,b.arrival);close(c.backupArrival!!,b.fallback!!.arrival)} }
        test("revision-bound preview, acknowledge, no duplicate commit") { val a=ReviewSession.accept(ReviewState(),ReviewInput(1,s,p),0);val b=ReviewSession.preview(a,1,a.result!!.primary!!.id,1);check(b.event==ReviewEvent.PREVIEWED);val c=ReviewSession.acknowledge(b,b.token!!,2);check(c.acknowledged);check(!ReviewSession.acknowledge(c,b.token,3).acknowledged) }
        test("stale/conflict/timeout clear token and require newer revision") { val i=ReviewInput(2,s,p);val a=ReviewSession.accept(ReviewState(),i,0);val b=ReviewSession.preview(a,2,a.result!!.primary!!.id,1);check(ReviewSession.accept(b,i.copy(revision=1),2).token==null);val c=ReviewSession.accept(b,i.copy(policy=p.copy(waitMinutes=20)),2);check(c.event==ReviewEvent.CONFLICT&&c.token==null);check(ReviewSession.accept(c,i,3).event==ReviewEvent.EXPIRED);check(ReviewSession.acknowledge(b,b.token!!,30).event==ReviewEvent.EXPIRED);check(ReviewSession.accept(c,i.copy(revision=3),4).event==ReviewEvent.APPLIED) }
        test("immutable nested snapshot; duplicate does not extend TTL") { val mutable=s.stations.toMutableList();val i=ReviewInput(1,s.copy(stations=mutable),p);val a=ReviewSession.accept(ReviewState(),i,0);mutable.clear();check(a.input!!.scenario.stations.size==s.stations.size);val d=ReviewSession.accept(a,a.input,29);check(d.event==ReviewEvent.DUPLICATE);check(ReviewSession.tick(d,30).event==ReviewEvent.EXPIRED) }
        test("degraded and wrong revision cannot preview") {val a=ReviewSession.accept(ReviewState(),ReviewInput(1,MockProvider.get(32.0,Event.NO_FALLBACK),p.copy(requireFallback=false)),0);check(ReviewSession.preview(a,1,a.result!!.primary!!.id,1).token==null);val b=ReviewSession.accept(a,ReviewInput(2,s,p),2);check(ReviewSession.preview(b,1,b.result!!.primary!!.id,3).token==null)}
        var total=0;var baselineSelected=0;var strictSelected=0;var degraded=0;var nearestHasBackup=0;var strictHasBackup=0
        test("1212-case common-domain comparison") { for(e in Event.values())for(soc in 0..100){val x=MockProvider.get(soc.toDouble(),e); val base=Engine.evaluate(x);val relaxed=RobustEngine.evaluate(x,p.copy(requireFallback=false));val strict=RobustEngine.evaluate(x,p);total++;if(base.primary!=null)baselineSelected++;if(relaxed.decision==Decision.DEGRADED)degraded++;if(relaxed.choices.firstOrNull{it.id==relaxed.nearest}?.backupId!=null)nearestHasBackup++;if(strict.primary!=null){strictSelected++;check(strict.primary!!.backupId!=null);strictHasBackup++};check(strict.choices.all{it.backupArrival!=null});check(strict.choices.map{it.id}.all{id->relaxed.choices.any{it.id==id}})};check(total==1212) }
        println("FIXTURE GRID: cases=$total baseline_selected=$baselineSelected strict_selected=$strictSelected relaxed_degraded=$degraded nearest_with_backup=$nearestHasBackup strict_with_backup=$strictHasBackup")
        test("20,000 seeded synthetic stress cases with independent arithmetic invariants") {
            val rng=Random(20261209);repeat(20000){
                val x=MockProvider.get(rng.nextDouble(0.0,100.0),Event.values()[rng.nextInt(Event.values().size)]);val v=x.vehicle?.copy(capacity=rng.nextDouble(20.0,150.0),efficiency=rng.nextDouble(1.0,12.0),reserve=rng.nextDouble(0.0,30.0));val input=x.copy(vehicle=v)
                val pp=StressPolicy(rng.nextInt(0,101),rng.nextInt(0,121),rng.nextDouble(0.0,10.0),rng.nextLong(0,901),rng.nextBoolean());val rr=RobustEngine.evaluate(input,pp)
                check(rr==RobustEngine.evaluate(input.copy(stations=input.stations.reversed(),legs=input.legs.reversed()),pp))
                if(v!=null)for(c in rr.choices){val st=input.stations.first{it.id==c.id};val factor=v.multiplier*(1+pp.extraPercent/100.0);val expected=v.soc-100*st.distance/v.efficiency*factor/v.capacity;close(c.stressedArrival,expected);check(c.stressedArrival+1e-9>=v.reserve);check(c.stressedArrival<=c.nominalArrival+1e-9);if(c.backupId!=null){val leg=input.legs.first{it.from==c.id&&it.to==c.backupId};close(c.backupArrival!!,expected-100*(leg.km/v.efficiency*factor+pp.idleKw*pp.waitMinutes/60)/v.capacity);check(c.backupArrival+1e-9>=v.reserve);check(c.backupTotalMinutes==st.minutes+leg.minutes+pp.waitMinutes)}else check(!pp.requireFallback)}
            }
        }
        println("PASS: $groups r4 check groups; simulation only; no actual vehicle or prediction validation")
    }
}
