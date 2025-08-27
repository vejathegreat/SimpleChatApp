package com.example.simplechatapp

import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

// Test rule to handle Timber in tests
class TimberTestRule : TestRule {
    override fun apply(base: Statement, description: Description): Statement {
        return object : Statement() {
            override fun evaluate() {
                try {
                    // Plant a test tree for Timber
                    if (!timber.log.Timber.forest().any { it is timber.log.Timber.DebugTree }) {
                        timber.log.Timber.plant(object : timber.log.Timber.Tree() {
                            override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
                                // No-op for tests
                            }
                        })
                    }
                    base.evaluate()
                } finally {
                    // Clean up
                    timber.log.Timber.uprootAll()
                }
            }
        }
    }
}
