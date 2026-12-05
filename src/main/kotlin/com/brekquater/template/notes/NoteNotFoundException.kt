// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template.notes

/** No note has the requested number. */
class NoteNotFoundException(id: Long) : RuntimeException("Note $id does not exist.")
