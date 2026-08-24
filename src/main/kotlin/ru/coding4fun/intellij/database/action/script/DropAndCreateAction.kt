package ru.coding4fun.intellij.database.action.script

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import ru.coding4fun.intellij.database.action.common.MsDataKeys
import ru.coding4fun.intellij.database.action.common.ScriptActionUtil.openScriptInEditor
import ru.coding4fun.intellij.database.model.tree.isReadOnly

class DropAndCreateAction : AnAction() {
	override fun actionPerformed(e: AnActionEvent) {
		val project = e.project ?: return
		val objects = e.getData(MsDataKeys.LABELS) ?: return
		openScriptInEditor(project,	objects, InvokeKind.DROP_AND_CREATE)
	}

	override fun update(event: AnActionEvent) {
		val objects = event.getData(MsDataKeys.LABELS)
		if (objects.isNullOrEmpty()) {
			event.presentation.isVisible = false
			return
		}
		event.presentation.isVisible = objects.all { !it.isReadOnly }
	}

	override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT
}