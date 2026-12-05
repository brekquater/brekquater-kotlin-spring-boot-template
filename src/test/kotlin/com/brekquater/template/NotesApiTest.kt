// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template

import java.net.http.HttpResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment
import org.springframework.boot.test.web.server.LocalServerPort

private const val OK = 200
private const val CREATED = 201
private const val NO_CONTENT = 204
private const val BAD_REQUEST = 400
private const val NOT_FOUND = 404
private const val PROBLEM_JSON = "application/problem+json"

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class NotesApiTest(@LocalServerPort port: Int) {

    private val http = TemplateHttpClient(port)

    @Test
    fun `lists the welcome note`() {
        val response = http.get("/notes")

        assertThat(response.statusCode()).isEqualTo(OK)
        assertThat(response.body()).contains("Welcome")
    }

    @Test
    fun `adds, finds and deletes a note`() {
        val created = http.post("/notes", """{"title":"Groceries","content":"Milk"}""")
        assertThat(created.statusCode()).isEqualTo(CREATED)
        val id = TemplateHttpClient.json(created)["id"].asLong()

        assertThat(http.get("/notes/$id").body()).contains("Groceries")
        assertThat(http.delete("/notes/$id").statusCode()).isEqualTo(NO_CONTENT)
        assertThat(http.get("/notes/$id").statusCode()).isEqualTo(NOT_FOUND)
    }

    @Test
    fun `reports a missing note as a problem detail`() {
        val response = http.get("/notes/999999")

        assertThat(response.statusCode()).isEqualTo(NOT_FOUND)
        assertThat(contentTypeOf(response)).startsWith(PROBLEM_JSON)
        assertThat(TemplateHttpClient.json(response)["detail"].asString()).isEqualTo("Note 999999 does not exist.")
    }

    @Test
    fun `rejects a note with a blank title`() = assertRejected(http.post("/notes", """{"title":" ","content":"Milk"}"""))

    @Test
    fun `rejects a note without a title`() = assertRejected(http.post("/notes", """{"content":"Milk"}"""))

    @Test
    fun `rejects a page size that is too large`() = assertRejected(http.get("/notes?size=1000"))

    @Test
    fun `rejects a note number that is not a number`() = assertRejected(http.get("/notes/abc"))

    @Test
    fun `serves Swagger UI`() {
        assertThat(http.get("/swagger-ui/index.html").statusCode()).isEqualTo(OK)
    }

    private fun assertRejected(response: HttpResponse<String>) {
        assertThat(response.statusCode()).isEqualTo(BAD_REQUEST)
        assertThat(contentTypeOf(response)).startsWith(PROBLEM_JSON)
    }

    private fun contentTypeOf(response: HttpResponse<String>) = response.headers().firstValue("Content-Type").orElse("")
}
