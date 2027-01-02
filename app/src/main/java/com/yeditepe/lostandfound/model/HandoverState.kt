package com.yeditepe.lostandfound.model

/**
 * Tracks the two-party handover confirmation flow shown in Figma screens 09–09.5.
 */
enum class HandoverState {
    /** No handover confirmation has been recorded yet. */
    NONE,

    /** Current user (finder) marked the item as handed over; awaiting recipient confirmation. */
    FINDER_CONFIRMED,

    /** The other party confirmed handover; awaiting current user's receipt confirmation. */
    OTHER_PARTY_CONFIRMED,

    /** Both parties confirmed handover; item is resolved/delivered. */
    COMPLETED
}
