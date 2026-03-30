package com.dmitriev.i.oleg.service;

import com.dmitriev.i.oleg.service.query.model.Column;
import com.dmitriev.i.oleg.service.query.model.TableMetaData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;

@Slf4j
@RequiredArgsConstructor
public class MetaDataHelper {
    private final JdbcTemplate jdbcTemplate;

    public TableMetaData getTableMetaData(String tableName) {
        var tableNameParts = getParts(tableName);
        var columns = new ArrayList<Column>();
        var pkColumnNames = new ArrayList<String>();
        var dbType = new AtomicReference<String>();
        jdbcTemplate.execute((ConnectionCallback<Void>) con -> {
            String currentSchema = con.getSchema();
            String tableSchema = ObjectUtils.firstNonNull(tableNameParts.schema,  currentSchema);
            DatabaseMetaData databaseMetaData = con.getMetaData();
            dbType.set(databaseMetaData.getDatabaseProductName());
            ResultSet columnsRs = databaseMetaData.getColumns(null, tableSchema, tableNameParts.name, null);
            while (columnsRs.next()) {
                var columnName = columnsRs.getString("COLUMN_NAME");
                var datatype = columnsRs.getInt("DATA_TYPE");
                columns.add(new Column(columnName, datatype));
            }

            ResultSet primaryKeys = databaseMetaData.getPrimaryKeys(null, tableSchema, tableNameParts.name);
            columnsRs.next();
            while (primaryKeys.next()) {
                pkColumnNames.add(primaryKeys.getString("COLUMN_NAME"));
            }

            return null;
        });

        if (columns.isEmpty()) {
            throw new UnsupportedOperationException("Not found any column for table " +  tableName);
        }

        if (pkColumnNames.size() != 1) {
            throw new UnsupportedOperationException("Should be one column primary key");
        }

        var idColumnName = pkColumnNames.getFirst();
        var idColumnIndex = IntStream.range(0, columns.size())
                .filter(i -> idColumnName.equals(columns.get(i).name()))
                .findFirst()
                .orElseThrow();

        return new TableMetaData(columns, idColumnIndex, dbType.get());
    }


    private TableNameParts getParts(String tableName) {
        var parts = tableName.split("\\.", 2);
        return parts.length == 2
                ? new TableNameParts(parts[0], parts[1])
                : new TableNameParts(null, tableName);
    }

    private record TableNameParts(String schema, String name) {
    }
}
