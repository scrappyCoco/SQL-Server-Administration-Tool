package ru.coding4fun.intellij.database.data.property.security

import com.intellij.openapi.project.Project

object SecurityDataProviders {
	fun getLogin(project: Project): LoginDataProvider =
		project.getService(LoginDataProvider::class.java)

	fun getCertificate(project: Project): CertificateDataProvider =
		project.getService(CertificateDataProvider::class.java)

	fun getAsymmetricKey(project: Project): AsymmetricKeyDataProvider =
		project.getService(AsymmetricKeyDataProvider::class.java)

	fun getCredential(project: Project): CredentialDataProvider =
		project.getService(CredentialDataProvider::class.java)

	fun getSymmetricKey(project: Project): SymmetricKeyDataProvider =
		project.getService(SymmetricKeyDataProvider::class.java)

	fun getCryptographicProvider(project: Project): CryptographicDataProvider =
		project.getService(CryptographicDataProvider::class.java)

	fun getServerAuditSpecificationProvider(project: Project): ServerAuditSpecificationDataProvider =
		project.getService(ServerAuditSpecificationDataProvider::class.java)

	fun getServerAuditProvider(project: Project): ServerAuditDataProvider =
		project.getService(ServerAuditDataProvider::class.java)

	fun getServerRole(project: Project): ServerRoleDataProvider =
		project.getService(ServerRoleDataProvider::class.java)
}