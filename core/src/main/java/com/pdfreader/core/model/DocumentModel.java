package com.pdfreader.core.model;

public abstract class DocumentModel {

    private final String path;

    protected DocumentModel(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }

}
