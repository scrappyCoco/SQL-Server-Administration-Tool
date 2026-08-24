package ru.coding4fun.intellij.database

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.ToggleAction
import com.intellij.ide.CommonActionsManager
import com.intellij.ide.projectView.PresentationData
import com.intellij.ide.util.treeView.NodeRenderer
import com.intellij.navigation.ItemPresentation
import com.intellij.navigation.NavigationItem
import com.intellij.openapi.Disposable
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.application.ReadAction
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.SimpleToolWindowPanel
import com.intellij.openapi.wm.ex.ToolWindowEx
import com.intellij.ui.PopupHandler
import com.intellij.ui.ScrollPaneFactory
import com.intellij.ui.TreeSpeedSearch
import com.intellij.util.xmlb.XmlSerializerUtil
import ru.coding4fun.intellij.database.action.connection.ConnectionFromDbAction
import ru.coding4fun.intellij.database.model.tree.TreeLabel
import ru.coding4fun.intellij.database.tree.MsTreeModel
import ru.coding4fun.intellij.database.ui.MsTree
import ru.coding4fun.intellij.database.view.MsViewOptions
import ru.coding4fun.intellij.database.view.TreeNodeDescriptor
import java.awt.Component
import javax.swing.JTree
import javax.swing.tree.TreeCellRenderer

@Service(Service.Level.PROJECT)
@State(
    name = "ru.coding4fun.intellij.database.MsView",
    storages = [Storage("msSqlAdmin.xml")]
)
class MsView(project: Project) : SimpleToolWindowPanel(true, true), PersistentStateComponent<MsViewOptions>, Disposable {
    private val viewOptions: MsViewOptions = MsViewOptions()

    override fun getState(): MsViewOptions {
        return viewOptions
    }

    override fun loadState(state: MsViewOptions) {
        XmlSerializerUtil.copyBean(state, viewOptions)
    }

    private val tree: MsTree
    val treeModel: MsTreeModel

    init {
        val cellRenderer = MyRenderer()
        treeModel = MsTreeModel(viewOptions)

        tree = MsTree(project).also {
            it.cellRenderer = cellRenderer
            it.model = treeModel
            it.isVisible = false
        }

        setContent(ScrollPaneFactory.createScrollPane(tree))
        TreeSpeedSearch(tree)

        PopupHandler.installPopupHandler(tree, "MssqlPopupMenuGroup", "Mssql tree")
    }

    fun setVisible() {
        tree.isVisible = true
    }

    companion object {
        @JvmStatic
        fun getInstance(project: Project): MsView {
            return project.getService(MsView::class.java)
        }
    }

    fun setupToolWindow(toolWindow: ToolWindowEx) {
        val group = DefaultActionGroup()

        group.addAction(
            object : ToggleAction("Group by Agent Category") {
                override fun isSelected(e: AnActionEvent): Boolean = viewOptions.groupByAgent
                override fun setSelected(e: AnActionEvent, state: Boolean) {
                    viewOptions.groupByAgent = state
                    treeModel.groupByAgent = state
                    treeModel.toggleGroupForAgent()
                }
                override fun getActionUpdateThread() = ActionUpdateThread.BGT
            }
        )

        group.addAction(
            object : ToggleAction("Group by Login Type") {
                override fun isSelected(e: AnActionEvent): Boolean = viewOptions.groupByLogin
                override fun setSelected(e: AnActionEvent, state: Boolean) {
                    viewOptions.groupByLogin = state
                    treeModel.groupByLogin = state
                    treeModel.toggleGroupForServerPrincipal()
                }
                override fun getActionUpdateThread() = ActionUpdateThread.BGT
            }
        )

        group.addAction(
            object : ToggleAction("Group by DB") {
                override fun isSelected(e: AnActionEvent): Boolean = viewOptions.groupByDb
                override fun setSelected(e: AnActionEvent, state: Boolean) {
                    viewOptions.groupByDb = state
                    treeModel.groupByDb = state
                    treeModel.toggleGroupForDb()
                }
                override fun getActionUpdateThread() = ActionUpdateThread.BGT
            }
        )

        toolWindow.setAdditionalGearActions(group)

        val actionsManager = CommonActionsManager.getInstance()
        val collapseAllAction = actionsManager.createCollapseAllHeaderAction(tree)
        toolWindow.setTitleActions(
            collapseAllAction,
            ConnectionFromDbAction()
        )
    }

    private inner class MyRenderer internal constructor() : TreeCellRenderer {
        internal var presentation: PresentationData = PresentationData()
        internal var nodeRenderer: NodeRenderer

        init {
            this.nodeRenderer = object : NodeRenderer() {
                override fun getPresentation(node: Any?): ItemPresentation? {
                    return this@MyRenderer.getPresentation(node)
                }
            }
        }

        internal fun getPresentation(node: Any?): ItemPresentation? {
            return ReadAction.compute<ItemPresentation, RuntimeException> {
                if (node is TreeLabel) {
                    TreeNodeDescriptor.updatePresentationForLabel(this@MyRenderer.presentation, node, viewOptions)
                    this@MyRenderer.presentation
                } else {
                    if (node is NavigationItem) node.presentation else null
                }
            }
        }

        override fun getTreeCellRendererComponent(
            tree: JTree,
            value: Any?,
            selected: Boolean,
            expanded: Boolean,
            leaf: Boolean,
            row: Int,
            hasFocus: Boolean
        ): Component {
            return nodeRenderer.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus)
        }
    }

    override fun dispose() {}
}