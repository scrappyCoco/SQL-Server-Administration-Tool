package ru.coding4fun.intellij.database.tree.folder

import ru.coding4fun.intellij.database.extension.treeLabel
import ru.coding4fun.intellij.database.model.tree.MsKind
import ru.coding4fun.intellij.database.model.tree.TreeLabel
import ru.coding4fun.intellij.database.tree.MsTreeModel
import javax.swing.tree.DefaultMutableTreeNode

class GroupFolderBuilder(folderNode: DefaultMutableTreeNode, treeModel: MsTreeModel, private val groupKind: MsKind) :
	FolderBuilder(folderNode, treeModel) {

	private val categoryFolders = mutableMapOf<String, DefaultMutableTreeNode>()

	override fun distribute(treeLabels: Collection<TreeLabel>) {
		for (treeLabel in treeLabels) {
			val groupName = if (treeLabel.groupName.isNullOrBlank()) "Uncategorized" else treeLabel.groupName!!
			val groupNode = categoryFolders.getOrPut(groupName) {
				val groupLabel = TreeLabel("", groupName, groupKind)
				val treeNode = DefaultMutableTreeNode(groupLabel)
				folderNode.add(treeNode)
				treeNode
			}
			if (groupNode.treeLabel.children == null) {
				groupNode.treeLabel.children = arrayListOf()
			}
			groupNode.treeLabel.children!!.add(treeLabel)
			groupNode.add(DefaultMutableTreeNode(treeLabel))
		}
	}
}