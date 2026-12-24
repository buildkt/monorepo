package com.buildkt.detekt

import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider

/**
 * The monorepo's architecture rules as a Detekt rule set. `config/config.yml` in this module's resources turns the
 * rules on.
 *
 * Module-level rules (a feature never depends on `data`, `domain` is a leaf) are enforced by the build's
 * `assertModuleGraph` task instead: a dependency that isn't declared can't be imported.
 */
class ArchitectureRuleSetProvider : RuleSetProvider {

    override val ruleSetId: RuleSetId = RuleSetId("architecture")

    override fun instance(): RuleSet =
        RuleSet(
            ruleSetId,
            listOf(
                ::HardcodedUiText,
                ::InjectedDispatcher,
                ::PaneInlineIo,
                ::RawErrorMessage,
            ),
        )
}
