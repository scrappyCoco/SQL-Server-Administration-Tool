package ru.coding4fun.intellij.database

import com.intellij.util.xmlb.XmlSerializerUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.coding4fun.intellij.database.client.MsResourceUtil
import ru.coding4fun.intellij.database.model.tree.MsKind
import ru.coding4fun.intellij.database.model.tree.TreeLabel
import ru.coding4fun.intellij.database.tree.MsTreeModel
import ru.coding4fun.intellij.database.tree.folder.LoginFolderBuilder
import ru.coding4fun.intellij.database.view.MsViewOptions
import javax.swing.tree.DefaultMutableTreeNode

class ApiVerificationTest {
    @Test
    fun testResourceLoading() {
        val sql1 = MsResourceUtil.readQuery("sql/tree/security/Audit.sql")
        assertNotNull(sql1)
        assertTrue(sql1.contains("server_audits"))

        val sql2 = MsResourceUtil.readQuery("/sql/tree/security/ServerPrincipal.sql")
        assertNotNull(sql2)
        assertTrue(sql2.contains("server_principals"))
    }

    @Test
    fun testXmlSerializerUtil() {
        val options = MsViewOptions(groupByAgent = false, groupByLogin = false, groupByDb = false)
        val target = MsViewOptions()
        XmlSerializerUtil.copyBean(options, target)
        assertEquals(false, target.groupByAgent)
        assertEquals(false, target.groupByLogin)
        assertEquals(false, target.groupByDb)
    }

    @Test
    fun testTreeLabelDefaultConstructor() {
        val label = TreeLabel()
        assertEquals("", label.id)
        assertEquals("", label.name)
        assertEquals(MsKind.UNDEFINED, label.kind)
    }

    @Test
    fun testLoginFolderBuilderDistribute() {
        val options = MsViewOptions()
        val model = MsTreeModel(options)
        val rootNode = model.root as DefaultMutableTreeNode
        val securityNode = rootNode.children().toList().first() as DefaultMutableTreeNode
        val serverPrincipalNode = securityNode.children().toList().first() as DefaultMutableTreeNode

        val folderBuilder = model.getFolderBuilder(MsKind.SERVER_PRINCIPAL_FOLDER)
        assertTrue(folderBuilder is LoginFolderBuilder)

        val labels = listOf(
            TreeLabel("1", "sa", MsKind.SQL_LOGIN, true),
            TreeLabel("2", "public", MsKind.SERVER_ROLE, null),
            TreeLabel("3", "NT SERVICE\\MSSQLSERVER", MsKind.WINDOWS_LOGIN, true)
        )

        folderBuilder.distribute(labels)
        assertEquals(3, serverPrincipalNode.childCount)
    }
}
