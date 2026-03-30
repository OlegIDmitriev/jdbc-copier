package com.dmitriev.i.oleg.service.query;

public abstract class QueryBuilder {
    protected QueryBuilder() {
    }

    public static SelectBuilder select() {
        return new SelectBuilder();
    }

    public static InsertBuilder insert() {
        return new InsertBuilder();
    }
}