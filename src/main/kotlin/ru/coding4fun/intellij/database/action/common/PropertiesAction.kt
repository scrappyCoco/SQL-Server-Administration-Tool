package ru.coding4fun.intellij.database.action.common

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import ru.coding4fun.intellij.database.action.PropertyHandler
import ru.coding4fun.intellij.database.model.tree.*

class PropertiesAction : AnAction() {
	override fun actionPerformed(e: AnActionEvent) {
		val project = e.project ?: return
		val selectedLabel = e.getData(MsDataKeys.LABELS)?.firstOrNull() ?: return
		PropertyHandler.openDialog(project, selectedLabel)
	}

	override fun update(e: AnActionEvent) {
		val objects = e.getData(MsDataKeys.LABELS)
		if (objects.isNullOrEmpty() || objects.size != 1) {
			e.presentation.isVisible = false
			return
		}

		val firstObject = objects[0]
		if (firstObject.kind.isFolder) {
			e.presentation.isVisible = false
			return
		}

		val isVisible =
			// Security.
			firstObject.isLogin ||
					firstObject.isCertificate ||
					firstObject.isAsymmetricKey ||
					firstObject.isCredential ||
					firstObject.isSymmetricKey ||
					firstObject.isCryptographicProvider ||
					firstObject.isServerAuditSpecification ||
					firstObject.isServerAudit ||
					firstObject.isServerRole ||
					// Sql Server Agent.
					firstObject.isJob ||
					firstObject.isOperator ||
					firstObject.isSchedule ||
					firstObject.isAlert

		e.presentation.isVisible = isVisible
	}

	override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT
}