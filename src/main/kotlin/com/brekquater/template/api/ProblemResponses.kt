// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template.api

import io.swagger.v3.core.converter.ModelConverters
import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.media.Content
import io.swagger.v3.oas.models.media.MediaType
import io.swagger.v3.oas.models.media.Schema
import org.springdoc.core.customizers.OpenApiCustomizer
import org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON_VALUE
import org.springframework.http.ProblemDetail
import org.springframework.stereotype.Component

private const val PROBLEM_SCHEMA = "#/components/schemas/ProblemDetail"

/**
 * Documents the body of every error response, which [ApiErrors] makes a problem detail. A controller then states only an
 * error's code and meaning: `@ApiResponse(responseCode = "404", description = "The note does not exist")`.
 */
@Component
internal class ProblemResponses : OpenApiCustomizer {

    override fun customise(document: OpenAPI) {
        val components = document.components ?: Components().also { document.components = it }
        ModelConverters.getInstance(true).readAll(ProblemDetail::class.java).forEach(components::addSchemas)
        document.paths.orEmpty().values
            .flatMap { it.readOperations() }
            .flatMap { it.responses.entries }
            .filter { (code, _) -> isError(code) }
            .forEach { (_, response) -> response.content = problem() }
    }

    private fun isError(code: String) = code.startsWith("4") || code.startsWith("5") || code == "default"

    private fun problem(): Content =
        Content().addMediaType(APPLICATION_PROBLEM_JSON_VALUE, MediaType().schema(Schema<Any>().`$ref`(PROBLEM_SCHEMA)))
}
