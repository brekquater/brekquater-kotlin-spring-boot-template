// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template.notes

import java.util.concurrent.ConcurrentSkipListMap
import java.util.concurrent.atomic.AtomicLong
import org.springframework.stereotype.Component

/**
 * Keeps notes in memory, so the template runs without a database. Replace this class with a Spring Data repository
 * when your service needs to keep its data.
 */
@Component
internal class NoteStore {

    private val notesById = ConcurrentSkipListMap<Long, Note>()
    private val lastId = AtomicLong()

    init {
        add("Welcome", "Open Swagger UI and click API maturity to see how this API scores.")
    }

    fun add(title: String, content: String): Note {
        val note = Note(lastId.incrementAndGet(), title, content)
        notesById[note.id] = note
        return note
    }

    fun get(id: Long): Note = notesById[id] ?: throw NoteNotFoundException(id)

    fun remove(id: Long) {
        notesById.remove(id) ?: throw NoteNotFoundException(id)
    }

    /** Returns the requested page of notes, oldest first. */
    fun page(pageNumber: Int, pageSize: Int): List<Note> =
        notesById.values.stream().skip(pageNumber.toLong() * pageSize).limit(pageSize.toLong()).toList()
}
