//package com.dmitriev.i.oleg.service;
//
//import com.dmitriev.i.oleg.config.properties.Options;
//import com.dmitriev.i.oleg.service.query.QueryBuilder;
//import com.dmitriev.i.oleg.service.query.model.Column;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.jdbc.core.BatchPreparedStatementSetter;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.stereotype.Service;
//
//import java.sql.PreparedStatement;
//import java.sql.SQLException;
//import java.util.ArrayList;
//import java.util.List;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class MyService {
//    private final JdbcTemplate sourceJdbcTemplate;
//    private final JdbcTemplate targetJdbcTemplate;
//    private final Options options;
//
//    private String selectQuery = "";
//    private String insertQuery = "";
//
//    public void start() {
//        var columns = List.of("id, name", "job");
//        var selectQuery = QueryBuilder.select()
//                .table(options.getSourceTable())
//                .columns(columns)
//                .idColumn("id")
//                .limit(1000)
//                .build();
//        var insertQuery = QueryBuilder.insert()
//                .table(options.getTargetTable())
//                .columns(columns)
//                .build();
//
//        Long lastMoveId = 0L;
//        MoveResult moveResult = null;
//        do {
//            moveResult = move(columns, lastMoveId, Long.MAX_VALUE);
//            lastMoveId = moveResult.lastId;
//        } while (moveResult.size == options.getBatchSize());
//    }
//
//
//    private MoveResult move(List<Column> columns, long startIndex, long endIndex) {
//        var values = sourceJdbcTemplate.query(selectQuery, new Object[]{startIndex, endIndex},rs -> {
//            List<List<Object>> result = new ArrayList<>();
//            while (rs.next()) {
//                List<Object> row = new ArrayList<>();
//                for (int i = 1; i <= columns.size(); i++) {
//                    row.add(rs.getObject(i));
//                }
//                result.add(row);
//            }
//            return result;
//        });
//
//        targetJdbcTemplate.batchUpdate(insertQuery, new BatchPreparedStatementSetter() {
//            @Override
//            public void setValues(PreparedStatement ps, int rowIndex) throws SQLException {
//                for (int columnIndex = 0; columnIndex < columns.size(); columnIndex++) {
//                    var value = values.get(rowIndex).get(columnIndex);
//                    var columnType = columns.get(columnIndex).type();
//                    ps.setObject(columnIndex + 1, value, columnType);
//                }
//            }
//
//            @Override
//            public int getBatchSize() {
//                return options.getBatchSize();
//            }
//        });
//
//        return new MoveResult((Long) values.getLast().get(0), values.size());
//    }
//
//    private record MoveResult(Long lastId, int size) {}
//}
