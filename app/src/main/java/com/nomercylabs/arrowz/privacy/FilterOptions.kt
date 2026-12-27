/*
 * Copyright (c) 2026 NoMercy Labs
 * SPDX-License-Identifier: MIT
 */

package com.nomercylabs.arrowz.privacy

/**
 * The part of a network rule after its `$`: which requests the pattern is for.
 *
 * Most options narrow the rule, so one we do not know refuses the whole rule.
 * Dropping it instead leaves `*$permissions=…` as `*`, which blocks the web.
 */
internal data class FilterOptions(
    val thirdParty: Boolean? = null,
    val kinds: Set<ResourceKind> = emptySet(),
    val includeDomains: Set<String> = emptySet(),
    val excludeDomains: Set<String> = emptySet(),
    private val namesUnseenKind: Boolean = false,
) {

    /** True when the rule is only for requests that never reach the matcher. */
    private val matchesNothing: Boolean
        get() = namesUnseenKind && kinds.isEmpty()

    private fun with(option: String): FilterOptions? {
        val negated: Boolean = option.startsWith('~')
        val name: String = option.removePrefix("~").substringBefore('=')

        return when (name) {
            "third-party", "3p" -> copy(thirdParty = !negated)
            "first-party", "1p" -> copy(thirdParty = negated)
            "domain", "from" -> withDomains(option.substringAfter('=', missingDelimiterValue = ""))
            in WITHOUT_EFFECT_ON_THE_MATCH -> this
            in UNSEEN_KINDS -> copy(namesUnseenKind = namesUnseenKind || !negated)
            else -> withKind(name, negated)
        }
    }

    private fun withDomains(value: String): FilterOptions {
        val (excluded: List<String>, included: List<String>) = value.split('|')
            .filter { domain -> domain.isNotEmpty() }
            .partition { domain -> domain.startsWith('~') }
        return copy(
            includeDomains = includeDomains + included,
            excludeDomains = excludeDomains + excluded.map { domain -> domain.removePrefix("~") },
        )
    }

    /** A negated kind means every other kind, which [kinds] cannot say, so it
     *  refuses the rule like an unknown option does. */
    private fun withKind(name: String, negated: Boolean): FilterOptions? {
        if (negated) return null
        return ResourceKind.forOption(name)?.let { kind -> copy(kinds = kinds + kind) }
    }

    companion object {
        private val WITHOUT_EFFECT_ON_THE_MATCH: Set<String> =
            setOf("all", "important", "match-case", "reason")

        /** Requests WebView does not hand us, or that the matcher always allows. */
        private val UNSEEN_KINDS: Set<String> =
            setOf("popup", "popunder", "ping", "websocket", "subdocument", "frame", "object")

        /** Null when the rule cannot be honoured or can never match. */
        fun parse(text: String): FilterOptions? {
            var options = FilterOptions()
            text.lowercase().split(',')
                .map { option -> option.trim() }
                .filter { option -> option.isNotEmpty() }
                .forEach { option -> options = options.with(option) ?: return null }
            return options.takeUnless { parsed -> parsed.matchesNothing }
        }
    }
}
