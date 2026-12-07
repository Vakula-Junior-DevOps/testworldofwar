package com.territory.core.sim

private const val FNV_OFFSET: Long = -0x340d631b7bdddcdbL
private const val FNV_PRIME: Long = 0x100000001b3L

/**
 * Контрольна сума стану матчу (FNV-1a по тіку, вузлах і загонах).
 * Однакова на всіх пристроях для однакового матчу — основа перевірки детермінізму й майбутнього lockstep.
 */
fun Match.checksum(): Long {
    var hash = FNV_OFFSET

    fun mix(value: Long) {
        hash = (hash xor value) * FNV_PRIME
    }
    mix(tick.toLong())
    nodes.forEach {
        mix(it.owner.toLong())
        mix(it.unitsMilli.toLong())
    }
    fleets.forEach {
        mix(it.id.toLong())
        mix(it.owner.toLong())
        mix(it.count.toLong())
        mix(it.toNode.toLong())
        mix(it.traveledMu.toLong())
    }
    return hash
}
