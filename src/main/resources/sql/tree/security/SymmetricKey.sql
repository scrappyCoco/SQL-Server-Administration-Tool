DECLARE @SEPARATOR NVARCHAR(MAX) = N':^%^:';
DECLARE @sql NVARCHAR(MAX) = N'';

SELECT @sql += N'UNION ALL
SELECT id        = N''' + REPLACE(databases.name, '''', '''''') + @SEPARATOR + N''' + CAST(symmetric_keys.symmetric_key_id AS NVARCHAR(MAX)),
       name      = symmetric_keys.name COLLATE DATABASE_DEFAULT,
       groupName = N''' + REPLACE(databases.name, '''', '''''') + N''',
       kind      = ''SYMMETRIC_KEY''
FROM ' + QUOTENAME(databases.name) + N'.sys.symmetric_keys
'
FROM sys.databases
WHERE state_desc = 'ONLINE'
  AND HAS_DBACCESS(name) = 1;

IF @sql IS NOT NULL AND LEN(@sql) > 0
BEGIN
    SET @sql = STUFF(@sql, 1, LEN(N'UNION ALL'), N'');
    SET @sql = N'SELECT * FROM (' + @sql + N') AS R ORDER BY name ASC;';
    EXEC (@sql);
END
ELSE
BEGIN
    SELECT id        = CAST(NULL AS NVARCHAR(50)),
           name      = CAST(NULL AS NVARCHAR(128)),
           groupName = CAST(NULL AS NVARCHAR(128)),
           kind      = CAST(NULL AS VARCHAR(50))
    WHERE 1 = 0;
END