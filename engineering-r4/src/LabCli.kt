package com.chargeguardian.core

/** Text protocol: fixed fields only; no arbitrary routes or live data. */
object LabCli {
    private fun q(s:String)="\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n")+"\""
    private fun json(r:RobustResult):String {
        val cs=r.choices.joinToString(",") { c -> """{"id":${q(c.id)},"nominal":${c.nominalArrival},"stressed":${c.stressedArrival},"backup":${c.backupId?.let{q(it)}?:"null"},"backupArrival":${c.backupArrival?:"null"},"minutes":${c.primaryMinutes},"backupMinutes":${c.backupTotalMinutes?:"null"},"risk":${q(c.risk.name)}}""" }
        val es=r.excluded.entries.joinToString(",") { q(it.key)+":"+q(it.value) }
        return """{"mode":"SIMULATION","engine":"r4","decision":${q(r.decision.name)},"reason":${q(r.reason)},"nearest":${r.nearest?.let{q(it)}?:"null"},"choices":[$cs],"excluded":{$es}}"""
    }
    @JvmStatic fun main(args:Array<String>) {
        require(args.size==7 || args.size==12) { "soc event extraPercent waitMinutes idleKw requireFallback sequence" }
        val soc=args[0].toDouble(); val e=Event.valueOf(args[1]); val p=StressPolicy(args[2].toInt(),args[3].toInt(),args[4].toDouble(),requireFallback=args[5].toBooleanStrict())
        require(soc.isFinite()&&soc in 0.0..100.0&&p.valid())
        val input=if(args.size==7) ReviewInput(1,MockProvider.get(soc,e),p) else {
            val v=MobileInput(args[0],args[7],args[8],args[9],args[10],Plug.valueOf(args[11]))
            requireNotNull(MobileR4Input(v,e,args[2],args[3],args[4],p.requireFallback).review(1)) { "Invalid vehicle or policy" }
        }
        val fixture=input.scenario
        val a=ReviewSession.accept(ReviewState(),input,0)
        val id=a.result!!.primary?.id ?: "NONE"
        val b=ReviewSession.preview(a,1,id,1)
        val trace=mutableListOf(a,b)
        val c=when(args[6]) {
            "ACK" -> b.token?.let{ReviewSession.acknowledge(b,it,2)} ?: b
            "STALE" -> ReviewSession.accept(b,input.copy(revision=0),2)
            "CONFLICT" -> ReviewSession.accept(b,input.copy(scenario=fixture.copy(network=false)),2)
            "EXPIRE" -> ReviewSession.tick(b,30)
            "UPDATE" -> ReviewSession.accept(b,input.copy(revision=2,scenario=fixture.copy(network=false)),2)
            "DUPLICATE" -> ReviewSession.accept(b,input,2)
            else -> error("Unsupported sequence")
        }
        trace.add(c)
        val records=trace.joinToString(",") { state -> """{"event":${q(state.event.name)},"revision":${state.input?.revision?:"null"},"previewActive":${state.token!=null},"acknowledged":${state.acknowledged},"tick":${state.lastTick},"decision":${state.result?.decision?.name?.let{q(it)}?:"null"}}""" }
        println(json(a.result).dropLast(1)+",\"trace\":[$records]}")
    }
}
