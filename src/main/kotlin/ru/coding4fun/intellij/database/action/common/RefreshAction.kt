package ru.coding4fun.intellij.database.action.common

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import ru.coding4fun.intellij.database.MsView
import ru.coding4fun.intellij.database.tree.MsTreeManager

class RefreshAction : AnAction() {
	override fun actionPerformed(event: AnActionEvent) {
		val project = event.project ?: return
		val treeModel = event.getData(MsDataKeys.TREE_MODEL) ?: MsView.getInstance(project).treeModel
		val nodes = event.getData(MsDataKeys.NODES)
		if (nodes.isNullOrEmpty()) {
			MsTreeManager.getInstance(project).refreshAll(treeModel)
		} else {
			MsTreeManager.getInstance(project).refreshSingleFolder(nodes.first(), treeModel)
		}
	}

	override fun update(event: AnActionEvent) {
		event.presentation.isEnabledAndVisible = event.project != null
	}

	override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT
}