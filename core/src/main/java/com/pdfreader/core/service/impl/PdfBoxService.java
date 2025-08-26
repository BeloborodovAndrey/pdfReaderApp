package com.pdfreader.core.service.impl;

import com.pdfreader.core.model.PdfDocument;
import com.pdfreader.core.model.PdfPage;
import com.pdfreader.core.service.abstraction.PdfService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

@Slf4j
@Service("pdfBoxService")
public class PdfBoxService implements PdfService {

    private PDDocument pdDocument;

    private PDFRenderer renderer;

    @Override
    public PdfDocument open(String path) {
        try {
            log.info("Opening PDF file: {}", path);
            this.pdDocument = PDDocument.load(new File(path));
            this.renderer = new PDFRenderer(pdDocument);
            return new PdfDocument(path);
        } catch (IOException e) {
            log.error("Failed to open PDF file: {}", path, e);
            throw new RuntimeException("Failed to open PDF: " + path, e);
        }
    }

    @Override
    public BufferedImage renderPage(String path, int pageIndex) {
        File file = new File(path);
        if (!file.exists()) {
            log.error("PDF file does not exist: {}", path);
            throw new IllegalArgumentException("File does not exist: " + path);
        }
        try (PDDocument document = PDDocument.load(file)) {
            log.info("Opened PDF: {} (pages: {})", path, document.getNumberOfPages());
            if (pageIndex < 0 || pageIndex >= document.getNumberOfPages()) {
                log.warn("Requested page {} out of bounds, defaulting to 0", pageIndex);
                pageIndex = 0;
            }
            PDFRenderer renderer = new PDFRenderer(document);
            BufferedImage img = renderer.renderImage(pageIndex);
            log.info("Rendered page {} of PDF {}", pageIndex, path);
            return img;
        } catch (IOException e) {
            log.error("Failed to render PDF: {}", path, e);
            throw new RuntimeException("Failed to render PDF: " + path, e);
        }
    }

    @Override
    public Integer getPageCount(PdfDocument document) {
        int pageCount = pdDocument.getNumberOfPages();
        log.info("PDF {} has {} pages", document.getPath(), pageCount);
        return pageCount;
    }

    @Override
    public PdfPage getPage(PdfDocument document, int pageNumber) {
        try {
            log.info("Rendering page {} of PDF {}", pageNumber, document.getPath());
            BufferedImage img = renderer.renderImage(pageNumber - 1);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "png", baos);
            return new PdfPage(pageNumber, baos.toByteArray());
        } catch (IOException e) {
            log.error("Failed to render page {} of {}", pageNumber, document.getPath(), e);
            throw new RuntimeException("Failed to render page " + pageNumber, e);
        }
    }

    @Override
    public void close(PdfDocument document) {
        try {
            log.info("Closing PDF file: {}", document.getPath());
            pdDocument.close();
        } catch (IOException e) {
            log.warn("Error while closing PDF file: {}", document.getPath(), e);
        }
    }

}
