// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/** Starts the template API. Rename the package and this class when you turn the template into your own service. */
@SpringBootApplication
class TemplateApplication

fun main(args: Array<String>) {
    runApplication<TemplateApplication>(*args)
}
