// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template.notes

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatExceptionOfType
import org.junit.jupiter.api.Test

private const val WELCOME_NOTE = 1L
private const val NO_SUCH_NOTE = 42L

class NoteControllerTest {

    private val controller = NoteController(NoteStore())

    @Test
    fun `starts with one welcome note`() {
        assertThat(controller.listNotes(0, 20).items.map { it.title }).containsExactly("Welcome")
    }

    @Test
    fun `numbers notes in the order they are added`() {
        val second = controller.addNote(NewNote("Second", "Text")).body!!

        assertThat(second.id).isEqualTo(2)
        assertThat(controller.listNotes(0, 20).items.map { it.id }).containsExactly(1L, 2L)
    }

    @Test
    fun `returns only the requested page`() {
        controller.addNote(NewNote("Second", "Text"))

        assertThat(controller.listNotes(1, 1).items.map { it.title }).containsExactly("Second")
    }

    @Test
    fun `forgets a deleted note`() {
        controller.deleteNote(WELCOME_NOTE)

        assertThatExceptionOfType(NoteNotFoundException::class.java)
            .isThrownBy { controller.findNote(WELCOME_NOTE) }
            .withMessage("Note 1 does not exist.")
    }

    @Test
    fun `refuses to delete a note that does not exist`() {
        assertThatExceptionOfType(NoteNotFoundException::class.java).isThrownBy { controller.deleteNote(NO_SUCH_NOTE) }
    }
}
