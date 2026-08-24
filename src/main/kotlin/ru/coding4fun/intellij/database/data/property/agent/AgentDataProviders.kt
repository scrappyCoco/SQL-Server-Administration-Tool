package ru.coding4fun.intellij.database.data.property.agent

import com.intellij.openapi.project.Project

object AgentDataProviders {
	fun getJob(project: Project): JobDataProvider = project.getService(JobDataProvider::class.java)
	fun getOperator(project: Project): OperatorDataProvider =
		project.getService(OperatorDataProvider::class.java)

	fun getSchedule(project: Project): ScheduleDataProvider =
		project.getService(ScheduleDataProvider::class.java)

	fun getAlert(project: Project): AlertDataProvider =
		project.getService(AlertDataProvider::class.java)
}