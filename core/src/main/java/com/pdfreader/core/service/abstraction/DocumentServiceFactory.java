package com.pdfreader.core.service.abstraction;

import com.pdfreader.core.model.DocumentModel;

import java.io.File;

public interface DocumentServiceFactory {

    DocumentService<DocumentModel> getService(File file);
}
