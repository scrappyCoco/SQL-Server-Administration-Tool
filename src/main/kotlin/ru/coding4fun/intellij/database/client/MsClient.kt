package ru.coding4fun.intellij.database.client

import com.intellij.notification.Notification
import com.intellij.notification.NotificationType
import com.intellij.notification.Notifications
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.progress.impl.BackgroundableProcessIndicator
import com.intellij.openapi.project.Project
import org.apache.commons.lang.text.StrSubstitutor
import java.util.concurrent.Semaphore
import java.util.function.Consumer

abstract class MsClient(val project: Project) {
	private val separator = ":^%^:"
	private val logger = Logger.getInstance(MsClient::class.java)

	fun separateId(objectId: String): List<String> = objectId.split(separator, ignoreCase = false, limit = 0)

	protected fun invokeComposite(
		taskDesc: String,
		queryDefinitions: List<QueryDefinition>,
		successHandler: Consumer<Unit>
	) {
		val task = object : Task.Backgroundable(project, taskDesc) {
			override fun run(indicator: ProgressIndicator) {
				var queryNumber = 0.0
				val total = queryDefinitions.size.toDouble().coerceAtLeast(1.0)
				for (queryDefinition in queryDefinitions) {
					queryNumber += 1.0
					indicator.text = queryDefinition.progressDesc
					indicator.fraction = queryNumber / total
					var queryFailed = false
					try {
						val request = invokeDbRequest(queryDefinition) { queryFailed = true }
						if (!queryFailed) {
							queryDefinition.consumer.accept(request)
						}
					} catch (e: Throwable) {
						logger.error("Error executing query ${queryDefinition.resPath}", e)
					}
				}
				indicator.stop()
			}

			override fun onSuccess() {
				super.onSuccess()
				successHandler.accept(Unit)
			}
		}

		val processIndicator = BackgroundableProcessIndicator(task)
		processIndicator.isIndeterminate = false
		processIndicator.start()
		ProgressManager.getInstance().runProcessWithProgressAsynchronously(task, processIndicator)
	}

	fun invokeDbRequest(
		queryDefinition: QueryDefinition,
		errorHandler: ((Throwable) -> Unit)
	): MsRequest {
		var sql = MsResourceUtil.readQuery(queryDefinition.resPath)
		if (queryDefinition.queryParameters?.any() == true) {
			val stringSubstitutor = StrSubstitutor(queryDefinition.queryParameters, "??", "??")
			sql = stringSubstitutor.replace(sql)
		}
		val request = MsRequest(project, sql)
		val semaphore = Semaphore(0, true)
		val released = java.util.concurrent.atomic.AtomicBoolean(false)
		fun releaseOnce() {
			if (released.compareAndSet(false, true)) {
				semaphore.release()
			}
		}

		request.onLastRowAdded = {
			releaseOnce()
		}
		request.promise.onError {
			logger.error(sql, it)
			errorHandler(it)
			Notifications.Bus.notify(
				Notification(
					"MsSql",
					"Unable to execute request",
					sql,
					NotificationType.ERROR
				)
			)
			releaseOnce()
		}
		request.promise.onProcessed {
			releaseOnce()
		}

		val messageBus = MsConnectionManager.client?.messageBus ?: MsConnectionManager.session?.messageBus
		if (messageBus != null) {
			messageBus.dataProducer.processRequest(request)
			semaphore.acquire()
		} else {
			val err = IllegalStateException("No active database session or client found.")
			logger.error(err)
			errorHandler(err)
		}

		return request
	}
}