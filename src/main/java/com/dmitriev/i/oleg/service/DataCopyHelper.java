package com.dmitriev.i.oleg.service;

import com.dmitriev.i.oleg.config.properties.Options;
import com.dmitriev.i.oleg.service.query.QueryBuilder;
import com.dmitriev.i.oleg.service.query.SelectBuilder;
import com.dmitriev.i.oleg.service.query.model.Column;
import com.dmitriev.i.oleg.service.query.model.TableMetaData;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.lang.Nullable;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class DataCopyHelper {
    private final JdbcTemplate sourceJdbcTemplate;
    private final JdbcTemplate targetJdbcTemplate;
    private final TableMetaData tableMetaData;
    private final Options options;

    private String selectQuery;
    private String selectQueryIdGreaterThan;
    private String selectQueryIdInterval;
    private String insertQuery;

    public DataCopyHelper(JdbcTemplate sourceJdbcTemplate, JdbcTemplate targetJdbcTemplate, Options options,
                          TableMetaData tableMetaData) {
        this.sourceJdbcTemplate = sourceJdbcTemplate;
        this.targetJdbcTemplate = targetJdbcTemplate;
        this.tableMetaData = tableMetaData;
        this.options = options;

        init();
    }

    public void init() {
        var columnNames = tableMetaData.columns().stream()
                .map(Column::name)
                .toList();

        var selectBuilder = QueryBuilder.select()
                .table(options.getSourceTable())
                .columns(columnNames)
                .idColumn(tableMetaData.idColumnName())
                .limit(options.getBatchSize());

        this.selectQuery = selectBuilder
                .build(SelectBuilder.Mode.NO_ID_CONDITION);
        this.selectQueryIdGreaterThan = selectBuilder
                .build(SelectBuilder.Mode.ID_GREATER_THAN);
        this.selectQueryIdInterval = selectBuilder
                .build(SelectBuilder.Mode.ID_BETWEEN_INTERVAL);

        this.insertQuery = QueryBuilder.insert()
                .table(options.getTargetTable())
                .columns(columnNames)
                .build();
    }

    public void copy() {
        log.info("Start copying rows");
        log.info("select query first batch: {}", selectQuery);
        log.info("select query: {}", selectQueryIdGreaterThan);
        log.info("insert query: {}", insertQuery);
        var copyResult = copyBatch(null);
        var firstId = copyResult.firstId;
        var lastId = copyResult.lastId;
        long count = copyResult.size;

        while (copyResult.size == options.getBatchSize()) {
            copyResult = copyBatch(lastId);
            count += copyResult.size;
            if (copyResult.lastId != null) {
                lastId = copyResult.lastId;
            }
        }

        log.info("Finish copying rows. Min id: {}, max id {}, {} rows copied", firstId, lastId, count);
    }

    private CopyResult copyBatch(Object previousLastId) {
        log.info("Start copy first {} rows{}", options.getBatchSize(),
                previousLastId == null ? "" : " where id > " + previousLastId);
        var values = previousLastId == null
                ? selectBatch()
                : selectBatch(previousLastId);
        if (values.isEmpty()) {
            return new CopyResult(null, null, 0);
        }

        var firstId = values.getFirst().get(tableMetaData.idColumnIndex());
        var lastId = values.getLast().get(tableMetaData.idColumnIndex());
        log.info("[{} - {}] rows selected. Total: {}", firstId, lastId, values.size());
        insertBatch(values);
        log.info("[{} - {}] rows inserted", firstId, lastId);

        return new CopyResult(firstId, lastId, values.size());
    }

    private List<List<Object>> selectBatch() {
        return sourceJdbcTemplate.query(selectQuery, new RsExtractor());
    }

    private List<List<Object>> selectBatch(Object idGreaterThan) {
        return sourceJdbcTemplate.query(selectQueryIdGreaterThan, new RsExtractor(), idGreaterThan);
    }

    private List<List<Object>> selectBatch(Object idStart, Object idEnd) {
        return sourceJdbcTemplate.query(
                selectQueryIdInterval,
                new RsExtractor(),
                idStart,
                idEnd
        );
    }

    private void insertBatch(List<List<Object>> values) {
        targetJdbcTemplate.batchUpdate(insertQuery, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(@NonNull PreparedStatement ps, int rowIndex) throws SQLException {
                for (int columnIndex = 0; columnIndex < tableMetaData.columns().size(); columnIndex++) {
                    var value = values.get(rowIndex).get(columnIndex);
                    var columnType = tableMetaData.columns().get(columnIndex).type();
                    ps.setObject(columnIndex + 1, value, columnType);
                }
            }

            @Override
            public int getBatchSize() {
                return values.size();
            }
        });
    }

    private static class RsExtractor implements ResultSetExtractor<List<List<Object>>> {
        @Nullable
        @Override
        public List<List<Object>> extractData(ResultSet rs) throws SQLException, DataAccessException {
            List<List<Object>> result = new ArrayList<>();
            var columnsSize = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                List<Object> row = new ArrayList<>();
                for (int i = 1; i <= columnsSize; i++) {
                    row.add(rs.getObject(i));
                }
                result.add(row);
            }
            return result;
        }
    }

    private record CopyResult(Object firstId, Object lastId, int size) {
    }
}
