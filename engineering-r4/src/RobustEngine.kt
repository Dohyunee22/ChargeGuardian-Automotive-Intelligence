package com.chargeguardian.core

/** Offline research only. Parameters are synthetic assumptions, not validated safety limits. */
data class StressPolicy(val extraPercent: Int = 20, val waitMinutes: Int = 10, val idleKw: Double = 1.5, val maxObservationAgeSeconds: Long = 900, val requireFallback: Boolean = true) {
    fun valid() = extraPercent in 0..100 && waitMinutes in 0..120 && idleKw.isFinite() && idleKw in 0.0..10.0 && maxObservationAgeSeconds in 0..900
}
data class RobustChoice(val id: String, val nominalArrival: Double, val stressedArrival: Double, val backupId: String?, val backupArrival: Double?, val primaryMinutes: Int, val backupTotalMinutes: Int?, val risk: Risk, val cost: Double)
enum class Decision { PROPOSED, DEGRADED, BLOCKED }
data class RobustResult(val decision: Decision, val choices: List<RobustChoice>, val excluded: Map<String,String>, val reason: String, val nearest: String?) { val primary get() = choices.firstOrNull() }
object RobustEngine {
    fun evaluate(input: Scenario, p: StressPolicy): RobustResult {
        fun blocked(reason:String) = RobustResult(Decision.BLOCKED, emptyList(), emptyMap(), reason, null)
        if(!p.valid()) return blocked("INVALID_POLICY")
        if(!Engine.bounded(input)) return blocked("SIZE_LIMIT")
        val s=Engine.frozen(input)
        val v=s.vehicle ?: return blocked("MISSING_VEHICLE")
        if(!v.valid()) return blocked("INVALID_VEHICLE")
        val nominal=Engine.evaluate(s)
        if(nominal.ranked.isEmpty()) return blocked(nominal.warning ?: "NO_ELIGIBLE_CANDIDATE").copy(excluded=nominal.excluded)
        // Transform travel + failure waiting into equivalent route energy. Keep actual physical distances in the original fixture.
        val factor=v.multiplier*(1+p.extraPercent/100.0)
        if(factor>3.0) return blocked("STRESS_OUTSIDE_MODEL_RANGE")
        val idleEnergy=p.idleKw*p.waitMinutes/60.0
        val equivalentKm=idleEnergy*v.efficiency/factor
        val stressed=s.copy(vehicle=v.copy(multiplier=factor), stations=s.stations.map { st ->
            st.copy(chargers=st.chargers.map { c ->
                if(Engine.fresh(c,s.now) && s.now-c.observedAt!!<=p.maxObservationAgeSeconds) c else c.copy(observedAt=null)
            })
        }, legs=s.legs.filter { it.minutes+p.waitMinutes<=1440 && it.km+equivalentKm<=10000.0 }.map { it.copy(km=it.km+equivalentKm,minutes=it.minutes+p.waitMinutes) })
        val r=Engine.evaluate(stressed)
        val choices=r.ranked.map { c ->
            val f=c.fallback
            RobustChoice(c.station.id,Engine.arrival(v,v.soc,c.station.distance)!!,c.arrival,f?.station?.id,f?.arrival,c.station.minutes,f?.let { c.station.minutes+it.minutes },c.risk,c.score)
        }
        val nearest=choices.minWithOrNull(compareBy<RobustChoice>{id -> s.stations.first{it.id==id.id}.distance}.thenBy{it.id})?.id
        val selected=if(p.requireFallback) choices.filter{it.backupId!=null} else choices
        val excluded=LinkedHashMap(r.excluded)
        if(p.requireFallback) choices.filter{it.backupId==null}.forEach{excluded[it.id]="NO_STRESS_FEASIBLE_FALLBACK"}
        val decision=when { selected.isEmpty()->Decision.BLOCKED; selected.first().backupId==null->Decision.DEGRADED; else->Decision.PROPOSED }
        val reason=when(decision){Decision.BLOCKED->"NO_CANDIDATE_UNDER_POLICY";Decision.DEGRADED->"NO_FALLBACK; PREVIEW DISABLED";Decision.PROPOSED->"SYNTHETIC_CONSTRAINTS_SATISFIED"}
        return RobustResult(decision,immutableList(selected),immutableMap(excluded),reason,nearest)
    }
}
