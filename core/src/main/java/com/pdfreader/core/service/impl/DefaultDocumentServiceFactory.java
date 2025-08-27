package com.pdfreader.core.service.impl;

import com.pdfreader.core.model.DocumentModel;
import com.pdfreader.core.service.abstraction.DocumentService;
import com.pdfreader.core.service.abstraction.DocumentServiceFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;

@Slf4j
@Component
public class DefaultDocumentServiceFactory implements DocumentServiceFactory {

    private final DocumentService<DocumentModel> pdfService;

    private final DocumentService<DocumentModel> txtService;

    public DefaultDocumentServiceFactory(
            DocumentService<DocumentModel> pdfService,
            DocumentService<DocumentModel> txtService
    ) {
        this.pdfService = pdfService;
        this.txtService = txtService;
    }

    public DocumentService<DocumentModel> getService(File file) {
        String name = file.getName().toLowerCase();
        if (name.endsWith(".pdf")) {
            return pdfService;
        } else if (name.endsWith(".txt")) {
            return txtService;
        } else {
            throw new RuntimeException("Unsupported format: " + file.getName());
        }
    }
}
