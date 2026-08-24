package ru.coding4fun.intellij.database.action.agent.tool

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import ru.coding4fun.intellij.database.action.KindPaths
import ru.coding4fun.intellij.database.action.common.ScriptActionUtil.updateVisibility
import ru.coding4fun.intellij.database.data.property.EmptyDataProvider
import ru.coding4fun.intellij.database.ui.displayDialog
import ru.coding4fun.intellij.database.ui.form.agent.tool.FindJobDialog

class FindJobAction : AnAction() {
	override fun actionPerformed(e: AnActionEvent) {
		val project = e.project ?: return
		displayDialog(FindJobDialog(), project, EmptyDataProvider.findJob, null)
	}

	override fun update(e: AnActionEvent) = updateVisibility(e, KindPaths.job)

	override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT
}