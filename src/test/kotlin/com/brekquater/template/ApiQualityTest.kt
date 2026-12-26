// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template

import java.nio.file.Files
import java.nio.file.Path
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.test.context.ActiveProfiles

/**
 * Keeps the API's design clean. Strict mode makes the application refuse to start while a blocker finding exists, and
 * the test fails when a change adds a finding that counts towards the score (BLOCKER, MAJOR or MINOR).
 *
 * The POM runs it after the other tests, so that it sees their reports from this build.
 */
@ActiveProfiles("local")
@SpringBootTest(
    webEnvironment = WebEnvironment.RANDOM_PORT,
    properties = ["brekquater.api.strict=true"],
)
class ApiQualityTest(@LocalServerPort private val port: Int) {

    @Test
    fun `the API has no findings`() {
        val client = TemplateHttpClient(port)
        // CI checks this file with the Brekquater GitHub Action.
        Files.writeString(Path.of("target", "openapi.json"), client.get("/v3/api-docs").body())
        val assessment = TemplateHttpClient.json(client.get("/brekquater/api/assessment"))

        assertThat(assessment["status"].asString()).isEqualTo("ASSESSED")
        // INFO findings are listed in the panel and never scored, so they do not fail the build.
        assertThat(assessment["findings"])
            .filteredOn { it["severity"].asString() != "INFO" }
            .isEmpty()
        assertThat(assessment["failedRules"]).isEmpty()
    }
}
