// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template.notes

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

private const val MAXIMUM_PAGE_SIZE = 100L
private const val ID_DESCRIPTION = "The note's number"

/**
 * A small notes API that follows the rules of the Brekquater API starter, except that it limits no rates. Copy its shape
 * for your own APIs.
 *
 * The error responses are documented here, next to the operations they belong to; `ApiErrors` produces them.
 */
@RestController
@RequestMapping("/notes")
@Tag(name = "Notes", description = "Adding, finding and deleting notes")
@ApiResponse(
    responseCode = "400",
    description = "The request is not valid",
    content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
)
@ApiResponse(
    responseCode = "404",
    description = "The note does not exist",
    content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
)
internal class NoteController(private val notes: NoteStore) {

    @Operation(summary = "List notes, one page at a time")
    @GetMapping
    fun listNotes(
        @Parameter(description = "The page to return, counted from 0")
        @RequestParam(defaultValue = "0") @Min(0) page: Int,
        @Parameter(description = "Notes per page")
        @RequestParam(defaultValue = "20") @Min(1) @Max(MAXIMUM_PAGE_SIZE) size: Int,
    ): List<Note> = notes.page(page, size)

    @Operation(summary = "Find one note by its number")
    @GetMapping("/{id}")
    fun findNote(@Parameter(description = ID_DESCRIPTION) @PathVariable id: Long): Note = notes.get(id)

    @Operation(summary = "Add a note")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun addNote(@Valid @RequestBody newNote: NewNote): Note = notes.add(newNote.title, newNote.content)

    @Operation(summary = "Delete a note")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteNote(@Parameter(description = ID_DESCRIPTION) @PathVariable id: Long) {
        notes.remove(id)
    }
}
