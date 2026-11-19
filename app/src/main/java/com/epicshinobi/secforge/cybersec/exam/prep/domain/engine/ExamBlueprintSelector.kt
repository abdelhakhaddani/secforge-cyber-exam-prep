package com.epicshinobi.secforge.cybersec.exam.prep.domain.engine

import com.epicshinobi.secforge.cybersec.exam.prep.core.model.DomainBlueprint
import com.epicshinobi.secforge.cybersec.exam.prep.core.model.Question
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.floor

@Singleton
class ExamBlueprintSelector @Inject constructor() {

    fun selectQuestionsForBlueprint(
        targetCount: Int,
        domains: List<DomainBlueprint>,
        allQuestions: List<Question>
    ): List<Question> {
        if (allQuestions.isEmpty() || domains.isEmpty()) return emptyList()

        val effectiveTarget = minOf(targetCount, allQuestions.size)
        val totalWeight = domains.sumOf { it.weightPercent }.coerceAtLeast(1)

        data class Quota(val domainId: String, val base: Int, val remainder: Double)

        val quotas = domains.map { domain ->
            val exact = effectiveTarget.toDouble() * (domain.weightPercent.toDouble() / totalWeight)
            val base = floor(exact).toInt()
            Quota(domain.id, base, exact - base)
        }.toMutableList()

        var remaining = effectiveTarget - quotas.sumOf { it.base }
        val sortedByRemainder = quotas.indices.sortedByDescending { quotas[it].remainder }
        for (idx in sortedByRemainder) {
            if (remaining <= 0) break
            quotas[idx] = quotas[idx].copy(base = quotas[idx].base + 1)
            remaining--
        }

        val questionsByDomain = allQuestions.groupBy { it.domainId }
        val selected = mutableListOf<Question>()
        val selectedIds = mutableSetOf<String>()

        for (quota in quotas) {
            val pool = questionsByDomain[quota.domainId].orEmpty().shuffled()
            val picked = pool.take(quota.base)
            selected.addAll(picked)
            selectedIds.addAll(picked.map { it.id })
        }

        if (selected.size < effectiveTarget) {
            val leftovers = allQuestions.filterNot { it.id in selectedIds }.shuffled()
            selected.addAll(leftovers.take(effectiveTarget - selected.size))
        }

        return selected.shuffled()
    }
}
