package com.dmitriev.i.oleg.service.query;

import org.apache.commons.text.StringSubstitutor;

import java.util.*;

public class InsertBuilder extends QueryBuilder {
    private final List<String> columns = new ArrayList<>();
    private String table;

    protected InsertBuilder() {
    }

    public InsertBuilder columns(List<String> columns) {
        this.columns.addAll(columns);
        return this;
    }

    public InsertBuilder columns(String... columns) {
        Collections.addAll(this.columns, columns);
        return this;
    }

    public InsertBuilder table(String table) {
        this.table = table;
        return this;
    }

    public String build() {
        var placeholders = new String[columns.size()];
        Arrays.fill(placeholders, "?");

        var sqlTemplate = "INSERT INTO ${table}(${columns}) VALUES (${placeholders});";
        var valuesMap = Map.of(
                "table", table,
                "columns", String.join(", ", columns),
                "placeholders", String.join(", ", placeholders)
        );
        var stringSubstitutor = new StringSubstitutor(valuesMap);
        return stringSubstitutor.replace(sqlTemplate);
    }
}