package com.dmitriev.i.oleg.service.query;

import org.apache.commons.text.StringSubstitutor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class SelectBuilder extends QueryBuilder {
    private final List<String> columns = new ArrayList<>();
    private int limit;
    private String idColumn;
    private String table;

    protected SelectBuilder() {
    }

    public SelectBuilder columns(List<String> columns) {
        this.columns.addAll(columns);
        return this;
    }

    public SelectBuilder columns(String... columns) {
        Collections.addAll(this.columns, columns);
        return this;
    }

    public SelectBuilder table(String table) {
        this.table = table;
        return this;
    }

    public SelectBuilder limit(int limit) {
        this.limit = limit;
        return this;
    }

    public SelectBuilder idColumn(String idColumn) {
        this.idColumn = idColumn;
        return this;
    }

    public String build(Mode mode) {
        var sqlTemplate = switch (mode) {
            case NO_ID_CONDITION -> "SELECT ${columns} FROM ${table} ORDER BY ${id} ASC LIMIT ${limit};";
            case ID_GREATER_THAN ->
                    "SELECT ${columns} FROM ${table} WHERE ${id} > ? ORDER BY ${id} ASC LIMIT ${limit};";
            case ID_BETWEEN_INTERVAL ->
                    "SELECT ${columns} FROM ${table} WHERE ${id} between ? and ? ORDER BY ${id} ASC LIMIT ${limit};";
        };

        var valuesMap = Map.of(
                "columns", String.join(", ", columns),
                "table", table,
                "id", idColumn,
                "limit", limit
        );
        var stringSubstitutor = new StringSubstitutor(valuesMap);
        return stringSubstitutor.replace(sqlTemplate);
    }

    public enum Mode {ID_GREATER_THAN, ID_BETWEEN_INTERVAL, NO_ID_CONDITION}
}