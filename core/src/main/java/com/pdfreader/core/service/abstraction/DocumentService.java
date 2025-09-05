package com.pdfreader.core.service.abstraction;

import java.awt.image.BufferedImage;

public interface DocumentService<D> {

    D open(String path);

    void close(D document);

    Integer getPageCount(D document);

    BufferedImage renderPage(String path, int pageIndex);

    int getSymbolsCount(D document, int pageNumber);

    String getFormat();

    BufferedImage renderPageScaled(String path, int pageIndex, float scale);
}
