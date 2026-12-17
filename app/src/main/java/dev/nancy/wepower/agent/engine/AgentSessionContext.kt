package dev.nancy.wepower.agent.engine

import dev.nancy.wepower.agent.environment.EnvironmentSnapshot
import dev.nancy.wepower.agent.tool.ToolVisibility
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext

/**
 * Carries the id of the session a turn is running in, as a coroutine-context element alongside
 * [dev.nancy.wepower.agent.ui.UiImageSink].
 *
 * The tool-invoker layer has no session parameter, so trigger tools (which need to know "which
 * session am I in" to create a SESSION-scoped trigger by default) read it from the current coroutine
 * context. Installed by WeAgentService around both `runTurn` and `runTriggeredTurn`.
 */
class AgentSessionContext(
    val sessionId: String,
    val environment: EnvironmentSnapshot? = null,
    val toolVisibility: ToolVisibility = ToolVisibility.fromGlobals(),
) : AbstractCoroutineContextElement(AgentSessionContext) {
    companion object Key : CoroutineContext.Key<AgentSessionContext>
}
