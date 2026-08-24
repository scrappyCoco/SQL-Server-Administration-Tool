DECLARE @ServerPrincipalId INT = ??serverPrincipalId??;

DECLARE @ROLE_TEMPLATE NVARCHAR(MAX) = N'UNION ALL
SELECT id           = ''$$DB_NAME_ESC$$:'' + CAST(Roles.principal_id AS VARCHAR(100)),
       name         = CAST(Roles.name COLLATE DATABASE_DEFAULT AS NVARCHAR(MAX)),
       isSelected   = CAST(MAX(IIF(server_principals.sid IS NULL, 0, 1)) AS BIT),
       databaseName = ''$$DB_NAME_ESC$$''
FROM [$$DB_NAME$$].sys.database_principals AS Roles
LEFT JOIN [$$DB_NAME$$].sys.database_role_members ON database_role_members.role_principal_id = Roles.principal_id
LEFT JOIN [$$DB_NAME$$].sys.database_principals AS Users ON Users.principal_id = database_role_members.member_principal_id
LEFT JOIN master.sys.server_principals
          ON server_principals.sid = Users.sid AND server_principals.principal_id = @ServerPrincipalId
WHERE Roles.type_desc = ''DATABASE_ROLE''
GROUP BY Roles.principal_id, Roles.name
';

DECLARE @roleSql NVARCHAR(MAX) = N'';

SELECT @roleSql += REPLACE(REPLACE(@ROLE_TEMPLATE, '[$$DB_NAME$$]', QUOTENAME(databases.name)), '$$DB_NAME_ESC$$', REPLACE(databases.name, '''', ''''''))
FROM sys.databases
WHERE databases.state_desc = 'ONLINE'
  AND HAS_DBACCESS(databases.name) = 1;

IF @roleSql IS NOT NULL AND LEN(@roleSql) > 0
BEGIN
    SET @roleSql = '
    SELECT *
    FROM (' + STUFF(@roleSql, 1, LEN('UNION ALL'), '') + ') AS Roles
    ORDER BY databaseName,
             IIF(name = ''public'', 0, 1),
             name;
    ';
    EXEC sys.sp_executesql @roleSql, N'@ServerPrincipalId INT', @ServerPrincipalId = @ServerPrincipalId;
END
ELSE
BEGIN
    SELECT id           = CAST(NULL AS NVARCHAR(100)),
           name         = CAST(NULL AS NVARCHAR(MAX)),
           isSelected   = CAST(0 AS BIT),
           databaseName = CAST(NULL AS NVARCHAR(128))
    WHERE 1 = 0;
END