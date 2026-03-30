package com.dmitriev.i.oleg.service.query.model;

import java.util.List;

public record TableMetaData(List<Column> columns, int idColumnIndex, String dbType) {
    public Column idColumn() {
        return columns.get(idColumnIndex);
    }

    public String idColumnName() {
        return idColumn().name();
    }

    public int idColumnType() {
        return idColumn().type();
    }
}
