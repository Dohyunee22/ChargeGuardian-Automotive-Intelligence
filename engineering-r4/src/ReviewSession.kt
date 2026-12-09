package com.chargeguardian.core

/** Revision-bound, expiring local preview; never dispatches navigation or vehicle commands. */
data class ReviewInput(val revision: Long, val scenario: Scenario, val policy: StressPolicy)
data class ReviewToken(val revision: Long, val stationId: String, val expiresAt: Long)
enum class ReviewEvent { APPLIED, DUPLICATE, STALE, CONFLICT, INVALID, EXPIRED, PREVIEWED, ACKNOWLEDGED, REJECTED }
data class ReviewState(val input: ReviewInput?=null, val result: RobustResult?=null, val event: ReviewEvent=ReviewEvent.INVALID, val token: ReviewToken?=null, val acceptedAt: Long=0, val lastTick: Long=0, val acknowledged: Boolean=false)
object ReviewSession {
    const val TTL=30L
    private fun invalid(s: ReviewState, e:ReviewEvent, tick:Long=s.lastTick)=s.copy(event=e,token=null,acknowledged=false,lastTick=maxOf(s.lastTick,tick))
    private fun validTick(t:Long)=t in 0..4102444800L
    private fun active(s:ReviewState,t:Long)=validTick(t) && t>=s.lastTick && t-s.acceptedAt<TTL && s.event in setOf(ReviewEvent.APPLIED,ReviewEvent.DUPLICATE,ReviewEvent.PREVIEWED,ReviewEvent.ACKNOWLEDGED)
    fun accept(s:ReviewState,i:ReviewInput,t:Long):ReviewState {
        if(!validTick(t)||t<s.lastTick||i.revision<0||!i.policy.valid()||!Engine.bounded(i.scenario)||i.scenario.source!="SIMULATION") return invalid(s,ReviewEvent.INVALID)
        val frozen=i.copy(scenario=Engine.frozen(i.scenario))
        val old=s.input
        if(old!=null && i.revision<old.revision) return invalid(s,ReviewEvent.STALE,t)
        if(old!=null && i.revision==old.revision) return if(old!=frozen) invalid(s,ReviewEvent.CONFLICT,t) else if(!active(s,t)) invalid(s,ReviewEvent.EXPIRED,t) else s.copy(event=ReviewEvent.DUPLICATE,lastTick=t)
        return ReviewState(frozen,RobustEngine.evaluate(frozen.scenario,i.policy),ReviewEvent.APPLIED,acceptedAt=t,lastTick=t)
    }
    fun preview(s:ReviewState,revision:Long,id:String,t:Long):ReviewState {
        if(!active(s,t)) return invalid(s,ReviewEvent.EXPIRED)
        if(s.acknowledged || s.input?.revision!=revision || s.result?.decision!=Decision.PROPOSED || s.result.primary?.id!=id) return invalid(s,ReviewEvent.REJECTED,t)
        return s.copy(event=ReviewEvent.PREVIEWED,token=ReviewToken(revision,id,s.acceptedAt+TTL),lastTick=t)
    }
    fun acknowledge(s:ReviewState,token:ReviewToken,t:Long):ReviewState {
        if(!active(s,t)) return invalid(s,ReviewEvent.EXPIRED)
        if(s.event !in setOf(ReviewEvent.PREVIEWED,ReviewEvent.DUPLICATE)||s.token!=token||s.acknowledged||t>=token.expiresAt) return invalid(s,ReviewEvent.REJECTED,t)
        return s.copy(event=ReviewEvent.ACKNOWLEDGED,token=null,acknowledged=true,lastTick=t)
    }
    fun tick(s:ReviewState,t:Long):ReviewState = if(active(s,t)) s.copy(lastTick=t) else invalid(s,ReviewEvent.EXPIRED,if(validTick(t))t else s.lastTick)
}
