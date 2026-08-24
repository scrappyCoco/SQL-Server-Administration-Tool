DECLARE @ServerPrincipalId INT = ??serverPrincipalId??;

DECLARE @searchQuery NVARCHAR(MAX) = N'';

SELECT @searchQuery += N'UNION ALL
SELECT
  defaultSchema = database_principals.default_schema_name COLLATE DATABASE_DEFAULT,
  id            = CAST(' + CAST(databases.database_id AS NVARCHAR(MAX)) + N' AS VARCHAR(10)),
  name          = ''' + REPLACE(databases.name, '''', '''''') + N''',
  [user]        = database_principals.name COLLATE DATABASE_DEFAULT,
  isSelected    = CAST(IIF(database_principals.sid IS NOT NULL, 1, 0) AS BIT)
FROM sys.server_principals
LEFT JOIN ' + QUOTENAME(databases.name) + N'.sys.database_principals ON database_principals.sid = server_principals.sid
WHERE @ServerPrincipalId = server_principals.principal_id
'
FROM sys.databases
WHERE databases.state_desc = 'ONLINE'
  AND HAS_DBACCESS(databases.name) = 1;

IF @searchQuery IS NOT NULL AND LEN(@searchQuery) > 0
BEGIN
    SET @searchQuery = '
    SELECT *
    FROM (' + STUFF(@searchQuery, 1, LEN(N'UNION ALL'), '') + ') AS Databases
    ORDER BY name;';
    EXEC sys.sp_executesql @searchQuery, N'@ServerPrincipalId INT', @ServerPrincipalId = @ServerPrincipalId;
END
ELSE
BEGIN
    SELECT defaultSchema = CAST(NULL AS NVARCHAR(128)),
           id            = CAST(NULL AS VARCHAR(10)),
           name          = CAST(NULL AS NVARCHAR(128)),
           [user]        = CAST(NULL AS NVARCHAR(128)),
           isSelected    = CAST(0 AS BIT)
    WHERE 1 = 0;
END