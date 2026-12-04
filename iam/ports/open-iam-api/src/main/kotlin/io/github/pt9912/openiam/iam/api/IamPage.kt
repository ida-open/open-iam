package io.github.pt9912.openiam.iam.api

/** Seite einer Liste (SPEC-288): [nextCursor] steht, wenn ein weiterer Eintrag folgt. */
data class IamPage<T>(val items: List<T>, val nextCursor: String?)
