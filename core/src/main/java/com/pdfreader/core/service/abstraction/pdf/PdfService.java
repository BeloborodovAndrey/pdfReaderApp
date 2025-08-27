package com.pdfreader.core.service.abstraction.pdf;

import com.pdfreader.core.model.pdf.PdfDocument;
import com.pdfreader.core.model.pdf.PdfPage;
import com.pdfreader.core.service.abstraction.DocumentService;

public interface PdfService extends DocumentService<PdfDocument> {

    PdfPage getPage(PdfDocument document, int pageNumber);

    @Override
    default String getFormat() {
        return "PDF";
    }
}
