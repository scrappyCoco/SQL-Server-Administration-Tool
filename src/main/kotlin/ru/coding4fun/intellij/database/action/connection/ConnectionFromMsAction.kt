package ru.coding4fun.intellij.database.action.connection

import com.intellij.database.console.session.DatabaseSessionManager
import com.intellij.database.dataSource.LocalDataSource
import com.intellij.database.psi.DbDataSource
import com.intellij.database.psi.DbElement
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.wm.ToolWindowManager
import com.intellij.psi.PsiElement
import ru.coding4fun.intellij.database.MsView
import ru.coding4fun.intellij.database.client.MsConnectionManager
import ru.coding4fun.intellij.database.client.MsDepartment
import ru.coding4fun.intellij.database.tree.MsTreeManager

class ConnectionFromMsAction : AnAction() {
	override fun actionPerformed(event: AnActionEvent) {
		val project = event.project ?: return
		val dataSource = getDbDataSource(event) ?: return
		val localDataSource = dataSource.delegate as? LocalDataSource ?: return
		MsConnectionManager.dbDataSource = dataSource

		val facade = DatabaseSessionManager.getFacade(project, localDataSource, null, null, null, MsDepartment)
		val client = facade.client()
		MsConnectionManager.client = client
		MsConnectionManager.session = client.session

		val treeModel = MsView.getInstance(project).treeModel
		MsTreeManager.getInstance(project).refreshAll(treeModel)

		val toolWindow = ToolWindowManager.getInstance(project).getToolWindow("MS SQL")
		toolWindow?.activate(null)
	}

	private fun getDbDataSource(event: AnActionEvent): DbDataSource? {
		val element = event.getData(CommonDataKeys.PSI_ELEMENT) as? PsiElement
		val dataSource = (element as? DbDataSource) ?: (element as? DbElement)?.dataSource ?: return null
		if (!dataSource.dbms.isMicrosoft) return null
		return dataSource
	}

	override fun update(event: AnActionEvent) {
		event.presentation.isEnabledAndVisible = event.project != null && getDbDataSource(event) != null
		super.update(event)
	}

	override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT
}