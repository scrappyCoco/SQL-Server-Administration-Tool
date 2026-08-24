package ru.coding4fun.intellij.database.client

import com.intellij.database.datagrid.DataRequest
import com.intellij.database.datagrid.GridColumn
import com.intellij.database.datagrid.GridDataRequest
import com.intellij.database.datagrid.GridRow
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import ru.coding4fun.intellij.database.model.property.agent.MsNotifyLevel
import ru.coding4fun.intellij.database.model.property.agent.alert.AlertType
import ru.coding4fun.intellij.database.model.property.security.MsServerAuditDestination
import ru.coding4fun.intellij.database.model.property.security.MsServerAuditOnFailureKind
import ru.coding4fun.intellij.database.model.tree.MsKind
import ru.coding4fun.intellij.database.ui.form.common.ModelModification
import java.util.*
import kotlin.reflect.KParameter
import kotlin.reflect.KType

class MsRequest(project: Project, sql: String) :
	DataRequest.RawQueryRequest(
		DataRequest.newOwner(),
		sql,
		DataRequest.newConstraints(0, 100_000, 0, 0, 0)
	) {
	var onLastRowAdded: (() -> Unit)? = null
	val resultSetRows: MutableList<GridRow> = LinkedList()
	val resultSetColumns: TreeMap<String, Int> = TreeMap(String.CASE_INSENSITIVE_ORDER)

	override fun addRows(context: GridDataRequest.Context, rows: List<GridRow>) {
		if (rows.isNotEmpty()) resultSetRows.addAll(rows)
	}

	override fun setColumns(context: GridDataRequest.Context, columns: Array<out GridColumn>) {
		super.setColumns(context, columns)
		columns.forEachIndexed { index, column ->
			val colName = column.name
			if (!colName.isNullOrBlank()) {
				resultSetColumns[colName] = index
			}
		}
	}

	override fun setColumns(
		context: GridDataRequest.Context,
		start: Int,
		count: Int,
		columns: Array<out GridColumn>,
		total: Int
	) {
		super.setColumns(context, start, count, columns, total)
		columns.forEachIndexed { index, column ->
			val colName = column.name
			if (!colName.isNullOrBlank()) {
				resultSetColumns[colName] = start + index
			}
		}
	}

	override fun updateColumns(context: GridDataRequest.Context, columns: Array<out GridColumn>) {
		super.updateColumns(context, columns)
		columns.forEachIndexed { index, column ->
			val colName = column.name
			if (!colName.isNullOrBlank()) {
				resultSetColumns[colName] = index
			}
		}
	}

	override fun afterLastRowAdded(context: GridDataRequest.Context, total: Int) {
		super.afterLastRowAdded(context, total)
		onLastRowAdded?.invoke()
	}

	fun findColumnIndex(paramName: String): Int? {
		val direct = resultSetColumns[paramName]
		if (direct != null) return direct

		// Try without underscores or case variation
		val simplified = paramName.replace("_", "").lowercase()
		for ((colName, idx) in resultSetColumns) {
			if (colName.replace("_", "").lowercase() == simplified) {
				return idx
			}
		}
		return null
	}

	fun getDefaultValue(kParameter: KParameter): Any? {
		val classifier = kParameter.type.classifier
		return when (classifier) {
			String::class, java.lang.String::class, CharSequence::class -> ""
			MsKind::class -> MsKind.UNDEFINED
			Boolean::class, java.lang.Boolean::class -> false
			Int::class, java.lang.Integer::class -> 0
			Short::class, java.lang.Short::class -> 0.toShort()
			Byte::class, java.lang.Byte::class -> 0.toByte()
			Long::class, java.lang.Long::class -> 0L
			Double::class, java.lang.Double::class -> 0.0
			Float::class, java.lang.Float::class -> 0.0f
			MsNotifyLevel::class -> MsNotifyLevel.Success
			MsServerAuditOnFailureKind::class -> MsServerAuditOnFailureKind.CONTINUE
			MsServerAuditDestination::class -> MsServerAuditDestination.FILE
			AlertType::class -> AlertType.SqlEvent
			ArrayList::class, List::class -> arrayListOf<Any>()
			else -> null
		}
	}

	fun convertValue(cellValue: Any?, kParameter: KParameter): Any? {
		if (cellValue == null) return null
		val classifier = kParameter.type.classifier

		return when (classifier) {
			Boolean::class, java.lang.Boolean::class -> {
				when (cellValue) {
					is Boolean -> cellValue
					is Number -> cellValue.toInt() != 0
					is CharSequence -> {
						val s = cellValue.toString().trim()
						s == "1" || s.equals("true", ignoreCase = true) || s.equals("yes", ignoreCase = true)
					}
					else -> true
				}
			}
			String::class, java.lang.String::class, CharSequence::class -> cellValue.toString()
			Int::class, java.lang.Integer::class -> {
				when (cellValue) {
					is Number -> cellValue.toInt()
					is Boolean -> if (cellValue) 1 else 0
					is CharSequence -> cellValue.toString().trim().toIntOrNull() ?: 0
					else -> cellValue.toString().toIntOrNull() ?: 0
				}
			}
			Short::class, java.lang.Short::class -> {
				when (cellValue) {
					is Number -> cellValue.toShort()
					is CharSequence -> cellValue.toString().trim().toShortOrNull() ?: 0.toShort()
					else -> 0.toShort()
				}
			}
			Byte::class, java.lang.Byte::class -> {
				when (cellValue) {
					is Number -> cellValue.toByte()
					is CharSequence -> cellValue.toString().trim().toByteOrNull() ?: 0.toByte()
					else -> 0.toByte()
				}
			}
			Long::class, java.lang.Long::class -> {
				when (cellValue) {
					is Number -> cellValue.toLong()
					is CharSequence -> cellValue.toString().trim().toLongOrNull() ?: 0L
					else -> 0L
				}
			}
			Double::class, java.lang.Double::class -> {
				when (cellValue) {
					is Number -> cellValue.toDouble()
					is CharSequence -> cellValue.toString().trim().toDoubleOrNull() ?: 0.0
					else -> 0.0
				}
			}
			Float::class, java.lang.Float::class -> {
				when (cellValue) {
					is Number -> cellValue.toFloat()
					is CharSequence -> cellValue.toString().trim().toFloatOrNull() ?: 0.0f
					else -> 0.0f
				}
			}
			MsNotifyLevel::class -> {
				val byteVal = (cellValue as? Number)?.toByte()
					?: cellValue.toString().trim().toByteOrNull()
					?: 1.toByte()
				notifyLevelMapping[byteVal] ?: MsNotifyLevel.Success
			}
			MsKind::class -> {
				val str = cellValue.toString().trim()
				MsKind.values().firstOrNull { it.name.equals(str, ignoreCase = true) } ?: MsKind.UNDEFINED
			}
			MsServerAuditOnFailureKind::class -> {
				val str = cellValue.toString().trim()
				MsServerAuditOnFailureKind.values().firstOrNull { it.name.equals(str, ignoreCase = true) }
					?: MsServerAuditOnFailureKind.CONTINUE
			}
			MsServerAuditDestination::class -> {
				val str = cellValue.toString().trim()
				MsServerAuditDestination.values().firstOrNull { it.name.equals(str, ignoreCase = true) }
					?: MsServerAuditDestination.FILE
			}
			AlertType::class -> {
				val str = cellValue.toString().trim()
				alertTypeMapping[str]
					?: AlertType.values().firstOrNull { it.name.equals(str, ignoreCase = true) }
					?: AlertType.SqlEvent
			}
			Date::class, java.util.Date::class, java.sql.Date::class, java.sql.Timestamp::class -> {
				cellValue as? Date ?: cellValue
			}
			else -> cellValue
		}
	}

	inline fun <reified T : Any> getObjects(): List<T> {
		if (resultSetRows.isEmpty()) return emptyList()
		val objects = ArrayList<T>(resultSetRows.size)

		val tConstructor = T::class.constructors.maxByOrNull { it.parameters.size } ?: return emptyList()
		val cParameterToColumnMap = tConstructor.parameters.mapIndexed { index, cParameter ->
			val colIdx = cParameter.name?.let { findColumnIndex(it) }
			if (colIdx != null) colIdx else if (index < (resultSetRows.firstOrNull()?.size ?: 0)) index else null
		}

		for (resultSetRow in resultSetRows) {
			val cParameterValues = arrayOfNulls<Any>(tConstructor.parameters.size)
			for (cParameterNumber in tConstructor.parameters.indices) {
				val kParameter = tConstructor.parameters[cParameterNumber]
				val columnNumber = cParameterToColumnMap[cParameterNumber]
				val cellValue = if (columnNumber != null && columnNumber < resultSetRow.size) {
					resultSetRow.getValue(columnNumber)
				} else {
					null
				}
				var converted = convertValue(cellValue, kParameter)
				if (converted == null && !kParameter.type.isMarkedNullable) {
					converted = getDefaultValue(kParameter)
				}
				cParameterValues[cParameterNumber] = converted
			}
			try {
				val objectInstance = tConstructor.call(*cParameterValues)
				objects.add(objectInstance)
			} catch (e: Throwable) {
				val errorMessage = "Unable to create class " + T::class.simpleName + ": " + e.message
				Logger.getInstance(MsRequest::class.java).error(errorMessage, e)
			}
		}

		return objects
	}

	inline fun <reified T : Any> getModObject(): ModelModification<T> = ModelModification(getObjects<T>().firstOrNull(), null)

	companion object {
		val notifyLevelMapping = MsNotifyLevel.values().associateBy { it.id }
		val alertTypeMapping = AlertType.values().associateBy { it.id }
	}
}