package ru.coding4fun.intellij.database.client

import com.intellij.openapi.util.io.StreamUtil
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

object MsResourceUtil {
	fun readQuery(resourcePath: String): String {
		val cleanPath = resourcePath.trimStart('/')
		val stream = MsResourceUtil::class.java.classLoader.getResourceAsStream(cleanPath)
			?: throw IllegalArgumentException("Resource not found: $cleanPath")
		return stream.use {
			InputStreamReader(it, StandardCharsets.UTF_8).use { reader ->
				StreamUtil.readText(reader)
			}
		}
	}
}