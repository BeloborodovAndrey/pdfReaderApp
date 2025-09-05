package com.pdfreader.core.service.abstraction.pdf;

import com.pdfreader.core.model.pdf.PdfDocument;
import com.pdfreader.core.model.pdf.PdfPage;
import com.pdfreader.core.service.abstraction.DocumentService;

import java.awt.image.BufferedImage;

public interface PdfService extends DocumentService<PdfDocument> {

    PdfPage getPage(PdfDocument document, int pageNumber);

    @Override
    BufferedImage renderPageScaled(String path, int pageIndex, float scale);
}
