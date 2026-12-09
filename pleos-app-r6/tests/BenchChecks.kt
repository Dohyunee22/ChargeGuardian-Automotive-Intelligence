package com.chargeguardian.pleoslab
import com.chargeguardian.core.*

object BenchChecks {
    @JvmStatic fun main(args:Array<String>) {
        var groups=0
        fun test(name:String, f:()->Unit){f();groups++;println("PASS: $name")}
        val start=Bench().enable(true)
        test("locked session cannot evaluate or acknowledge") {
            check(Bench().evaluate(100).review.input==null)
            check(Bench().preview(100).ack(100)==Bench())
        }
        test("default fixture uses shared engine exactly") {
            val b=start.evaluate(100)
            check(b.active && b.review.result==RobustEngine.evaluate(start.model.review(1)!!.scenario,start.model.policy()!!))
            check(b.review.result!!.decision==Decision.PROPOSED)
            check(kotlin.math.abs(b.review.result.primary!!.stressedArrival-24.8)<1e-8)
        }
        test("revision-bound preview and local ACK") {
            val b=start.evaluate(100).preview(101)
            check(b.review.token!=null)
            val a=b.ack(102);check(a.review.acknowledged && a.review.token==null)
            check(a.ack(103)==a)
        }
        test("expiry boundary cannot acknowledge") {
            val b=start.evaluate(100).preview(101)
            check(b.tick(129).active)
            check(!b.tick(130).active)
            check(!b.ack(130).review.acknowledged)
        }
        test("input edits discard old review and revision advances") {
            val b=start.evaluate(100).preview(101)
            val changed=b.change(b.model.copy(extra="21"))
            check(!changed.active && changed.review.token==null && changed.ack(102)==changed)
            check(changed.evaluate(103).revision==2L)
        }
        test("exit and restart clear review") {
            val b=start.evaluate(100).preview(101).enable(false)
            check(!b.active && b.review.token==null)
            check(!b.enable(true).active)
        }
        test("invalid or unavailable inputs never preview") {
            val invalid=start.change(start.model.copy(extra="101")).evaluate(100)
            check(!invalid.active)
            for(e in listOf(Event.OFFLINE,Event.MISSING,Event.NO_LOCATION)){
                val b=start.change(start.model.copy(event=e)).evaluate(100).preview(101)
                check(b.review.token==null && !b.review.acknowledged)
            }
        }
        test("backward clock and exhausted revision reject") {
            val b=start.evaluate(100).preview(99)
            check(b.review.token==null && !b.active)
            check(start.copy(revision=Long.MAX_VALUE).evaluate(100).review.input==null)
        }
        test("4,848 fixture inputs match common engine") {
            var cases=0
            for(e in Event.values())for(p in Plug.values())for(soc in 0..100){
                val m=start.model.copy(event=e,vehicle=start.model.vehicle.copy(soc=soc.toString(),plug=p))
                val input=m.review(1)!!
                val b=start.change(m).evaluate(100)
                check(b.review.result==RobustEngine.evaluate(input.scenario,input.policy))
                check(b.review.result!!.choices.all{it.backupId!=null})
                if(b.review.result.decision!=Decision.PROPOSED)check(b.preview(101).review.token==null)
                cases++
            }
            check(cases==4848)
        }
        println("PASS: $groups Pleos lab host groups; 4,848 synthetic parity cases; no Android/Pleos runtime verification")
    }
}
