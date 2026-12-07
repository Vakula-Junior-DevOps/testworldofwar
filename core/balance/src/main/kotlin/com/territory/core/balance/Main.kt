package com.territory.core.balance

import com.territory.core.model.MatchConfig
import com.territory.core.sim.SimTime
import java.io.File
import kotlin.system.exitProcess

private const val DEFAULT_MAX_SEC = 600

private const val USAGE =
    """usage: --level <id> --dump [--max-sec N]
  --level <id>   level from assets/levels/<id>.json
  --dump         print the match as text
  --max-sec N    stop after N seconds of match time (default $DEFAULT_MAX_SEC)"""

/** Точка входу харнесу. Поки що підтримує тільки `--level <id> --dump` (Фаза 1). */
fun main(args: Array<String>) {
    val options = parseArgs(args)
    val level = options["level"]
    if (level == null || "dump" !in options) {
        System.err.println(USAGE)
        exitProcess(2)
    }
    val maxSec = options["max-sec"]?.toIntOrNull() ?: DEFAULT_MAX_SEC
    val assets = Assets(File("."))
    val config = MatchConfig(assets.level(level), assets.balance())
    Dump(System.out).run(config, ScriptedDriver(), maxSec * SimTime.TICKS_PER_SECOND)
}

/** `--key value` і `--flag` → мапа. */
internal fun parseArgs(args: Array<String>): Map<String, String> {
    val result = LinkedHashMap<String, String>()
    var i = 0
    while (i < args.size) {
        val key = args[i].removePrefix("--")
        val value = args.getOrNull(i + 1)?.takeUnless { it.startsWith("--") }
        result[key] = value ?: ""
        i += if (value == null) 1 else 2
    }
    return result
}
