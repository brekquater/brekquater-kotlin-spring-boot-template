// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template

import org.junit.jupiter.api.Test
import org.springframework.modulith.core.ApplicationModules

/** Fails when a package reaches into another one's internals, or two depend on each other (Spring Modulith). */
class ModularityTests {

    @Test
    fun `modules are sound`() {
        ApplicationModules.of(TemplateApplication::class.java).verify()
    }
}
