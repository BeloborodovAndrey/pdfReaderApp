package com.pdfreader.core.service.impl.pdf;

import com.pdfreader.core.model.pdf.PdfDocument;
import com.pdfreader.core.model.pdf.PdfPage;
import com.pdfreader.core.service.abstraction.pdf.PdfService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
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
        try {
            log.info("Rendering page {} of PDF: {}", pageIndex, path);
            try (PDDocument document = PDDocument.load(new File(path))) {
                org.apache.pdfbox.rendering.PDFRenderer renderer =
                        new org.apache.pdfbox.rendering.PDFRenderer(document);
                return renderer.renderImageWithDPI(pageIndex, 150f);
            }
        } catch (Exception e) {
            log.error("Failed to render page {} of PDF {}: {}", pageIndex, path, e.getMessage(), e);
            throw new RuntimeException(e);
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

    @Override
    public int getSymbolsCount(PdfDocument document, int pageNumber) {
        try {
            log.info("Counting symbols on page {} of PDF: {}", pageNumber, document.getPath());
            try (PDDocument pdDoc = PDDocument.load(new File(document.getPath()))) {
                PDFTextStripper stripper = new PDFTextStripper();
                stripper.setStartPage(pageNumber + 1);
                stripper.setEndPage(pageNumber + 1);
                String text = stripper.getText(pdDoc);
                int count = text.length();
                log.info("Symbols on page {}: {}", pageNumber, count);
                return count;
            }
        } catch (Exception e) {
            log.error("Failed to count symbols on page {} of PDF {}: {}", pageNumber, document.getPath(), e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public String getFormat() {
        return "PDF";
    }

    @Override
    public BufferedImage renderPageScaled(String path, int pageIndex, float scale) {
        try (PDDocument document = PDDocument.load(new File(path))) {
            PDFRenderer renderer = new PDFRenderer(document);
            float baseDpi = 150f; // базовое качество рендера
            return renderer.renderImageWithDPI(pageIndex, baseDpi * scale);
        } catch (IOException e) {
            throw new RuntimeException("Failed to render scaled page", e);
        }
    }

}
