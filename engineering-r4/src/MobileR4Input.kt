package com.chargeguardian.core

/** Shared simulation adapter: the Android UI and local CLI use the same validation and fixtures. */
data class MobileR4Input(val vehicle: MobileInput, val event: Event, val extra: String, val wait: String, val idle: String, val strict: Boolean) {
    fun policy(): StressPolicy? {
        fun whole(s:String) = s.trim().takeIf{it.length in 1..3 && it.all{c->c in '0'..'9'}}?.toIntOrNull()
        val kw=idle.trim().takeIf{it.length in 1..24 && it.matches(Regex("[0-9]+(?:\\.[0-9]+)?"))}?.toDoubleOrNull() ?: return null
        return StressPolicy(whole(extra) ?: return null,whole(wait) ?: return null,kw,requireFallback=strict).takeIf{it.valid()}
    }
    fun review(revision:Long): ReviewInput? {
        if(revision<0) return null
        return ReviewInput(revision,vehicle.fixture(event) ?: return null,policy() ?: return null)
    }
}
