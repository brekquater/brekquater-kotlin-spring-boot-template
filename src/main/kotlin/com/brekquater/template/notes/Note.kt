// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template.notes

import io.swagger.v3.oas.annotations.media.Schema

/**
 * A note, as the API returns it.
 *
 * @property id the note's number
 * @property title a short heading
 * @property content the text of the note
 */
data class Note(
    @field:Schema(example = "1") val id: Long,
    @field:Schema(example = "Groceries") val title: String,
    @field:Schema(example = "Milk and bread") val content: String,
)
