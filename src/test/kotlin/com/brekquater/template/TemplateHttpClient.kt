// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpRequest.BodyPublishers
import java.net.http.HttpResponse
import java.net.http.HttpResponse.BodyHandlers
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper

/** Calls the running application over real HTTP, the way a browser or Swagger UI would. */
internal class TemplateHttpClient(private val port: Int) {

    private val client = HttpClient.newHttpClient()

    fun get(path: String) = send(request(path))

    fun post(path: String, jsonBody: String) = send(
        request(path).header("Content-Type", "application/json").POST(BodyPublishers.ofString(jsonBody)),
    )

    fun delete(path: String) = send(request(path).DELETE())

    private fun request(path: String) = HttpRequest.newBuilder(URI.create("http://localhost:$port$path"))

    private fun send(request: HttpRequest.Builder): HttpResponse<String> =
        client.send(request.build(), BodyHandlers.ofString())

    companion object {
        private val JSON = JsonMapper.builder().build()

        fun json(response: HttpResponse<String>): JsonNode = JSON.readTree(response.body())
    }
}
