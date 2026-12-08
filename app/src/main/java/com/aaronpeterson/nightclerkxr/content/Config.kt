package com.aaronpeterson.nightclerkxr.content

object Config {
    /** Night Clerk relay (POST {text, history} -> {reply, clues, accused, found}). Unreachable means offline mode. */
    const val CLERK_ENDPOINT = "https://aaron-oracle-arm.taile9a2ca.ts.net/nightclerk/chat"
}
