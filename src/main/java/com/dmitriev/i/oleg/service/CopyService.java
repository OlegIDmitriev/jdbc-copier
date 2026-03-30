package com.dmitriev.i.oleg.service;

import com.dmitriev.i.oleg.config.properties.Options;
import com.dmitriev.i.oleg.config.properties.model.CopyMode;
import com.dmitriev.i.oleg.service.query.QueryBuilder;
import com.dmitriev.i.oleg.service.query.model.Column;
import com.dmitriev.i.oleg.service.query.model.TableMetaData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CopyService {
    private final JdbcTemplate sourceJdbcTemplate;
    private final JdbcTemplate targetJdbcTemplate;
    private final Options options;


    public void start() {
        var sourceMetaDataHelper = new MetaDataHelper(sourceJdbcTemplate);
        var targetMetaDataHelper = new MetaDataHelper(targetJdbcTemplate);
        var sourceTableMetaData = sourceMetaDataHelper.getTableMetaData(options.getSourceTable());
        var targetTableMetaData = targetMetaDataHelper.getTableMetaData(options.getTargetTable());
        log.info("Source table: {}, target table: {}", options.getSourceTable(), options.getTargetTable());
        log.info("Source metadata: {}:", sourceTableMetaData);
        log.info("Target metadata: {}:", targetTableMetaData);

        var copyHelper = new DataCopyHelper(sourceJdbcTemplate, targetJdbcTemplate, options, sourceTableMetaData);
        copyHelper.copy();
    }

//    private TableMetaData compare(TableMetaData source, TableMetaData target) {
//        var sourceColumnMap = source.columns().stream()
//                .collect(Collectors.groupingBy(Column::name));
//        var targetColumnMap = target.columns().stream()
//                .collect(Collectors.groupingBy(Column::name));
//
//        if (options.getCopyMode() == CopyMode.STRICT) {
//            sourceColumnMap.keySet().c
//        }
//
//        if(options.getCopyMode() == CopyMode.EXISTING_COLUMNS_ONLY) {
//
//        }
//    }
}
