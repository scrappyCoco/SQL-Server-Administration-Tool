package ru.coding4fun.intellij.database.action.connection

import com.intellij.database.console.session.DatabaseSessionManager
import com.intellij.database.dataSource.LocalDataSource
import com.intellij.database.psi.DbDataSource
import com.intellij.database.psi.DbPsiFacade
import com.intellij.icons.AllIcons
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.ui.popup.PopupStep
import com.intellij.openapi.ui.popup.util.BaseListPopupStep
import com.intellij.openapi.wm.ToolWindowManager
import ru.coding4fun.intellij.database.MsView
import ru.coding4fun.intellij.database.client.MsConnectionManager
import ru.coding4fun.intellij.database.client.MsDepartment
import ru.coding4fun.intellij.database.tree.MsTreeManager

class ConnectionFromDbAction :
	AnAction("Add Connection", "Choose connection created by DataGrip", AllIcons.General.Add) {
	override fun actionPerformed(event: AnActionEvent) {
		val project = event.project ?: return
		val dataSources = DbPsiFacade.getInstance(project).dataSources.filter { it.dbms.isMicrosoft }
		if (dataSources.isEmpty()) {
			Messages.showInfoMessage(
				project,
				"No Microsoft SQL Server data sources found. Please configure a SQL Server data source in the Database tool window first.",
				"MS SQL Administration"
			)
			return
		}
		val icons = dataSources.map { AllIcons.Providers.SqlServer }.toList()
		val baseListPopupStep = object : BaseListPopupStep<DbDataSource>("Choose datasource", dataSources, icons) {
			override fun onChosen(selectedValue: DbDataSource?, finalChoice: Boolean): PopupStep<*>? {
				if (selectedValue != null && finalChoice) {
					MsConnectionManager.dbDataSource = selectedValue
					val localDataSource = selectedValue.delegate as? LocalDataSource ?: return FINAL_CHOICE
					val facade = DatabaseSessionManager.getFacade(project, localDataSource, null, null, null, MsDepartment)
					val client = facade.client()
					MsConnectionManager.client = client
					MsConnectionManager.session = client.session

					val treeModel = MsView.getInstance(project).treeModel
					MsTreeManager.getInstance(project).refreshAll(treeModel)

					val toolWindow = ToolWindowManager.getInstance(project).getToolWindow("MS SQL")
					toolWindow?.activate(null)
				}
				return FINAL_CHOICE
			}
		}
		val popup = JBPopupFactory.getInstance().createListPopup(baseListPopupStep)
		popup.showInBestPositionFor(event.dataContext)
	}

	override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT
}