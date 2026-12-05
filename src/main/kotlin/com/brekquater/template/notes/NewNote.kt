// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template.notes

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

private const val MAXIMUM_TITLE_LENGTH = 100
private const val MAXIMUM_CONTENT_LENGTH = 2000

/**
 * What a client sends to add a note.
 *
 * @property title a short heading
 * @property content the text of the note
 */
data class NewNote(
    @field:Schema(example = "Groceries") @field:NotBlank @field:Size(max = MAXIMUM_TITLE_LENGTH) val title: String,
    @field:Schema(example = "Milk and bread") @field:NotBlank @field:Size(max = MAXIMUM_CONTENT_LENGTH)
    val content: String,
)
