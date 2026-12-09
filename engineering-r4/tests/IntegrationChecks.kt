package com.chargeguardian.core

object IntegrationChecks {
    @JvmStatic fun main(args:Array<String>) {
        var count=0
        fun test(name:String,f:()->Unit){f();count++;println("PASS: $name")}
        val v=MobileInput("32","60","5","10","1",Plug.CCS1)
        val input=MobileR4Input(v,Event.NORMAL,"20","10","1.5",true)
        test("shared adapter equals r4 fixture") { val i=input.review(1)!!;check(i.scenario==MockProvider.get(32.0,Event.NORMAL));check(i.policy==StressPolicy());check(RobustEngine.evaluate(i.scenario,i.policy)==RobustEngine.evaluate(MockProvider.get(32.0,Event.NORMAL),StressPolicy())) }
        test("invalid mobile stress fields rejected") {for(i in listOf(input.copy(extra="101"),input.copy(wait="121"),input.copy(idle="NaN"),input.copy(extra="1.2"),input.copy(idle="1e0"),input.copy(vehicle=v.copy(capacity="0"))))check(i.review(1)==null);check(input.review(-1)==null)}
        test("same shared inputs produce repeatable decisions across all events and plugs") {for(e in Event.values())for(p in Plug.values())for(soc in 0..100){val i=input.copy(vehicle=v.copy(soc=soc.toString(),plug=p),event=e).review(1)!!;val a=ReviewSession.accept(ReviewState(),i,100);check(a.result==RobustEngine.evaluate(i.scenario,i.policy));check(a.result!!.choices.all{it.backupId!=null})}}
        test("review acknowledgement and invalidation at exact boundary") {val a=ReviewSession.accept(ReviewState(),input.review(1)!!,100);val b=ReviewSession.preview(a,1,a.result!!.primary!!.id,101);check(ReviewSession.acknowledge(b,b.token!!,129).acknowledged);check(!ReviewSession.acknowledge(b,b.token,130).acknowledged);val updated=ReviewSession.accept(b,input.copy(extra="30").review(2)!!,102);check(updated.token==null&&!updated.acknowledged)}
        test("missing vehicle and invalid connector cases remain fail closed") {val i=input.copy(event=Event.MISSING).review(1)!!;check(ReviewSession.accept(ReviewState(),i,0).result!!.decision==Decision.BLOCKED);val j=input.copy(vehicle=v.copy(plug=Plug.AC1)).review(1)!!;check(ReviewSession.accept(ReviewState(),j,0).result!!.choices.all{it.backupId!=null})}
        println("PASS: $count integration groups; 4,848 synthetic adapter cases; no Android runtime or real vehicle validation")
    }
}
