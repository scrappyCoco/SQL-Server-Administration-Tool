package ru.coding4fun.intellij.database.model.property.agent.job

import ru.coding4fun.intellij.database.model.common.Copyable
import ru.coding4fun.intellij.database.model.common.Identity

data class MsJobStep(
	override var id: String = "",
	override var name: String = "",
	var number: Int = 1,
	var type: String = "TSQL",
	var onSuccessAction: Short = 1,
	var onFailureAction: Short = 2,
	var command: String = "",
	var dbName: String? = null,
	var proxyName: String? = null,
	var retryAttempts: Int = 0,
	var retryInterval: Int = 0,
	var outputFile: String? = null,
	var appendFile: Boolean = false,
	var overrideFile: Boolean = false,
	var stepHistory: Boolean = false,
	var jobHistory: Boolean = false,
	var abortEvent: Boolean = false,
	var appendTable: Boolean = false,
	var overrideTable: Boolean = false
) : Identity, Copyable<MsJobStep> {
	override fun getCopy(): MsJobStep = copy()
	override fun toString(): String = name
}