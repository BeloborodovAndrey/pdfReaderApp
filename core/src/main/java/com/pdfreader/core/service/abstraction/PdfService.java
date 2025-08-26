package com.pdfreader.core.service.abstraction;

import com.pdfreader.core.model.PdfDocument;
import com.pdfreader.core.model.PdfPage;

import java.awt.image.BufferedImage;

public interface PdfService {

    BufferedImage renderPage(String path, int pageIndex);

    PdfDocument open(String path);

    Integer getPageCount(PdfDocument document);

    PdfPage getPage(PdfDocument document, int pageNumber);

    void close(PdfDocument document);

    int getSymbolsCount(PdfDocument document, int pageNumber);
}
