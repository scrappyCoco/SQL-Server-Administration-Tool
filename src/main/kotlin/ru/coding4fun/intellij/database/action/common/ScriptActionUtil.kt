package ru.coding4fun.intellij.database.action.common

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiFileFactory
import com.intellij.sql.dialects.mssql.MsDialect
import ru.coding4fun.intellij.database.action.script.InvokeKind
import ru.coding4fun.intellij.database.client.MsResourceUtil
import ru.coding4fun.intellij.database.data.property.agent.AgentDataProviders
import ru.coding4fun.intellij.database.data.property.security.ModelDataProvider
import ru.coding4fun.intellij.database.data.property.security.SecurityDataProviders
import ru.coding4fun.intellij.database.extension.appendLnIfAbsent
import ru.coding4fun.intellij.database.generation.ScriptGeneratorBase
import ru.coding4fun.intellij.database.generation.agent.JobGenerator
import ru.coding4fun.intellij.database.generation.agent.OperatorGenerator
import ru.coding4fun.intellij.database.generation.agent.ScheduleGenerator
import ru.coding4fun.intellij.database.generation.security.*
import ru.coding4fun.intellij.database.model.tree.*
import ru.coding4fun.intellij.database.ui.form.ModelDialog
import java.util.*
import java.util.function.Consumer

object ScriptActionUtil {
	fun updateVisibility(e: AnActionEvent, labelKinds: Set<MsKind>) {
		val labels = e.getData(MsDataKeys.LABELS)
		if (labels.isNullOrEmpty()) {
			e.presentation.isVisible = false
			return
		}

		e.presentation.isVisible = labels.any { labelKinds.contains(it.kind) }
	}

	fun openSqlDocument(sqlCode: String, project: Project) {
		val psiFileFactory = PsiFileFactory.getInstance(project)
		val fileEditorManager = FileEditorManager.getInstance(project)

		val psiFile = psiFileFactory.createFileFromText(MsDialect.INSTANCE, sqlCode)
		psiFile.virtualFile.rename(null, "generated_" + UUID.randomUUID().toString().substring(0, 8) + ".sql")

		fileEditorManager.openFile(psiFile.virtualFile, true)
	}


	fun openScriptByResourceHandler(event: AnActionEvent, handlers: Map<MsKind, ResourceActionHandler>) {
		val project = event.project ?: return
		val selectedLabel = event.getData(MsDataKeys.LABELS)?.firstOrNull() ?: return
		val actionHandler = handlers[selectedLabel.kind] ?: return
		val resourceUri = actionHandler.resource
		val filedValue = actionHandler.fieldToSubstitute.invoke(selectedLabel)
		val script = substituteResource(resourceUri, filedValue)
		openSqlDocument(script, project)
	}

	private fun substituteResource(resourceUri: String, objectId: String): String {
		val queryTemplate = MsResourceUtil.readQuery(resourceUri)
		return String.format(queryTemplate, objectId)
	}


	fun <Model> openSqlDocument(
		modelDialog: ModelDialog<Model>,
		project: Project
	) {
		val script = if (modelDialog.isAlterMode) {
			modelDialog.scriptGenerator.getAlterScript(modelDialog.model)
		} else modelDialog.scriptGenerator.getCreateScript(modelDialog.model)

		openSqlDocument(script, project)
	}

	fun openScriptInEditor(
		project: Project,
		objects: Array<TreeLabel>,
		invokeKind: InvokeKind
	) {
		val scriptBuilder = StringBuilder()

		for (obj in objects.take(1)) {
			fun <Model> create(
				modelDataProvider: ModelDataProvider<Model>,
				modelGeneratorBase: ScriptGeneratorBase<Model>
			) {
				modelDataProvider.getModel(obj.id, Consumer { model ->
					val scriptText = when (invokeKind) {
						InvokeKind.CREATE -> modelGeneratorBase.getCreateScript(model, true)
						InvokeKind.DROP -> modelGeneratorBase.getDropScript(model)
						InvokeKind.DROP_AND_CREATE -> modelGeneratorBase.getDropAndCreateScript(model)
					}
					scriptBuilder.appendLnIfAbsent()
					scriptBuilder.append(scriptText)
					openSqlDocument(scriptBuilder.toString(), project)
				})
			}

			when {
				obj.isLogin -> create(SecurityDataProviders.getLogin(project), LoginGenerator)
				obj.isCredential -> create(SecurityDataProviders.getCredential(project), CredentialGenerator)
				obj.isCertificate -> create(SecurityDataProviders.getCertificate(project), CertificateGenerator)
				obj.isAsymmetricKey -> create(SecurityDataProviders.getAsymmetricKey(project), AsymmetricKeyGenerator)
				obj.isCryptographicProvider -> create(
					SecurityDataProviders.getCryptographicProvider(project),
					CryptographicProviderGenerator
				)
				obj.isSymmetricKey -> create(SecurityDataProviders.getSymmetricKey(project), SymmetricKeyGenerator)
				obj.isServerAuditSpecification -> create(
					SecurityDataProviders.getServerAuditSpecificationProvider(project),
					ServerAuditSpecificationGenerator
				)
				obj.isServerRole -> create(SecurityDataProviders.getServerRole(project), ServerRoleGenerator)
				obj.isServerAudit -> create(SecurityDataProviders.getServerAuditProvider(project), ServerAuditGenerator)
				obj.isOperator -> create(AgentDataProviders.getOperator(project), OperatorGenerator)
				obj.isSchedule -> create(AgentDataProviders.getSchedule(project), ScheduleGenerator)
				obj.isJob -> create(AgentDataProviders.getJob(project), JobGenerator)
				else -> Unit
			}
		}
	}

	fun updateByResourceHandler(event: AnActionEvent, actionHandlers: HashMap<MsKind, ResourceActionHandler>) {
		val selectedLabel = event.getData(MsDataKeys.LABELS)?.firstOrNull()
		if (selectedLabel == null) {
			event.presentation.isVisible = false
			return
		}
		val labelKind = selectedLabel.kind
		val actionHandler = actionHandlers[labelKind]
		if (actionHandler != null) {
			event.presentation.isVisible = true
			event.presentation.text = actionHandler.text
			if (actionHandler.updateAction != null) actionHandler.updateAction.invoke(selectedLabel, event)
		} else {
			event.presentation.isVisible = false
		}
	}
}