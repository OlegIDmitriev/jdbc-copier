//package com.dmitriev.i.oleg.service;
//
//import com.dmitriev.i.oleg.config.properties.Options;
//import com.dmitriev.i.oleg.service.query.QueryBuilder;
//import com.dmitriev.i.oleg.service.query.model.Column;
//import com.dmitriev.i.oleg.service.query.model.TableMetaData;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.jdbc.core.BatchPreparedStatementSetter;
//import org.springframework.jdbc.core.JdbcTemplate;
//
//import java.sql.PreparedStatement;
//import java.sql.SQLException;
//import java.util.ArrayList;
//import java.util.List;
//
//@Slf4j
//public class DataCopyHelperBackup {
//    private final JdbcTemplate sourceJdbcTemplate;
//    private final JdbcTemplate targetJdbcTemplate;
//    private final Options options;
//    private final TableMetaData tableMetaData;
//
//    private String selectQuery;
//    private String insertQuery;
//
//    public DataCopyHelperBackup(JdbcTemplate sourceJdbcTemplate, JdbcTemplate targetJdbcTemplate, Options options,
//                                TableMetaData tableMetaData) {
//        this.sourceJdbcTemplate = sourceJdbcTemplate;
//        this.targetJdbcTemplate = targetJdbcTemplate;
//        this.options = options;
//        this.tableMetaData = tableMetaData;
//        init();
//    }
//
//    public void init() {
//        var columnNames = tableMetaData.columns().stream()
//                .map(Column::name)
//                .toList();
//
//        this.selectQuery = QueryBuilder.select()
//                .table(options.getSourceTable())
//                .columns(columnNames)
//                .idColumn(tableMetaData.idColumnName())
//                .limit(options.getBatchSize())
//                .build();
//        this.insertQuery = QueryBuilder.insert()
//                .table(options.getTargetTable())
//                .columns(columnNames)
//                .build();
//    }
//
//    public void copy(long startId, long endId) {
//        log.info("Start copy rows where id between {} and {}", startId, endId);
//        long batchMinId = startId;
//        long count = 0L;
//        CopyResult copyResult;
//        do {
//            copyResult = copySingleBatch(batchMinId, endId);
//            batchMinId = copyResult.lastId + 1;
//            count += copyResult.size;
//        } while (copyResult.size == options.getBatchSize());
//        log.info("Finish copy rows where id between {} and {}. {} rows copied", startId, endId,  count);
//    }
//
//    private CopyResult copySingleBatch(long minId, long maxId) {
//        log.info("Start copy first {} rows where id >= {}", options.getBatchSize(), minId);
//        var values = selectSingleBatch(minId, maxId);
//        if  (values.isEmpty()) {
//            return new CopyResult(minId, 0);
//        }
//        var firstId = (Long) values.getFirst().get(tableMetaData.idColumnIndex());
//        var lastId = (Long) values.getLast().get(tableMetaData.idColumnIndex());
//        log.info("[{} - {}] rows selected. Total: {}", firstId, lastId, values.size());
//
//        insertSingleBatch(values);
//        log.info("[{} - {}] rows inserted. Total: {}", firstId, lastId, values.size());
//
//        return new CopyResult(lastId, values.size());
//    }
//
//    private List<List<Object>> selectSingleBatch(long minId, long maxId) {
//        return sourceJdbcTemplate.query(selectQuery, new Object[]{minId, maxId}, rs -> {
//            List<List<Object>> result = new ArrayList<>();
//            while (rs.next()) {
//                List<Object> row = new ArrayList<>();
//                for (int i = 1; i <= tableMetaData.columns().size(); i++) {
//                    row.add(rs.getObject(i));
//                }
//                result.add(row);
//            }
//            return result;
//        });
//    }
//
//    private void insertSingleBatch(List<List<Object>> values) {
//        targetJdbcTemplate.batchUpdate(insertQuery, new BatchPreparedStatementSetter() {
//            @Override
//            public void setValues(PreparedStatement ps, int rowIndex) throws SQLException {
//                for (int columnIndex = 0; columnIndex < tableMetaData.columns().size(); columnIndex++) {
//                    var value = values.get(rowIndex).get(columnIndex);
//                    var columnType = tableMetaData.columns().get(columnIndex).type();
//                    ps.setObject(columnIndex + 1, value, columnType);
//                }
//            }
//
//            @Override
//            public int getBatchSize() {
//                return values.size();
//            }
//        });
//    }
//
//    private record CopyResult(Long lastId, int size) {
//    }
//}
