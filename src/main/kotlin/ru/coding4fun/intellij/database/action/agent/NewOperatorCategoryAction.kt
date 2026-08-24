package ru.coding4fun.intellij.database.action.agent

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import ru.coding4fun.intellij.database.action.KindPaths
import ru.coding4fun.intellij.database.action.common.ScriptActionUtil.openSqlDocument
import ru.coding4fun.intellij.database.action.common.ScriptActionUtil.updateVisibility
import ru.coding4fun.intellij.database.generation.agent.AgentCategoryUtil

class NewOperatorCategoryAction : AnAction() {
	override fun actionPerformed(e: AnActionEvent) {
		val project = e.project ?: return
		val script = AgentCategoryUtil.getAddScript(AgentCategoryUtil.Kind.Operator)
		openSqlDocument(script, project)
	}

	override fun update(e: AnActionEvent) = updateVisibility(e, KindPaths.operator)

	override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT
}