package com.chargeguardian.pleoslab

import com.chargeguardian.core.*

/** Offline fixture-only session. No vehicle state, transport or navigation integration. */
data class Bench(
    val enabled: Boolean = false,
    val model: MobileR4Input = MobileR4Input(MobileInput("32", "60", "5", "10", "1", Plug.CCS1), Event.NORMAL, "20", "10", "1.5", true),
    val revision: Long = 0,
    val review: ReviewState = ReviewState()
) {
    val active: Boolean get() = enabled && review.input != null && review.event in setOf(ReviewEvent.APPLIED, ReviewEvent.DUPLICATE, ReviewEvent.PREVIEWED, ReviewEvent.ACKNOWLEDGED)
    fun enable(value: Boolean) = if (enabled == value) this else copy(enabled = value, review = ReviewState())
    fun change(value: MobileR4Input) = if (model == value) this else copy(model = value, review = ReviewState())
    fun evaluate(now: Long): Bench {
        if (!enabled || revision == Long.MAX_VALUE) return copy(review = ReviewState())
        val next = revision + 1
        val input = model.review(next) ?: return copy(review = ReviewState())
        return copy(revision = next, review = ReviewSession.accept(review, input, now))
    }
    fun tick(now: Long) = if (active) copy(review = ReviewSession.tick(review, now)) else this
    fun preview(now: Long): Bench {
        if (!active) return this
        val candidate = review.result?.primary ?: return this
        return copy(review = ReviewSession.preview(review, revision, candidate.id, now))
    }
    fun ack(now: Long): Bench {
        if (!active) return this
        val token = review.token ?: return this
        return copy(review = ReviewSession.acknowledge(review, token, now))
    }
}
