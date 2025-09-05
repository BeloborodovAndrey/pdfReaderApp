package com.pdfreader.core.service.impl.txt;

import com.pdfreader.core.model.txt.TxtDocument;
import com.pdfreader.core.model.txt.TxtPage;
import com.pdfreader.core.service.abstraction.txt.TxtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@Service("txtBoxService")
public class TxtBoxService implements TxtService {

    private List<String> lines;
    private static final int LINES_PER_PAGE = 40;

    @Override
    public TxtDocument open(String path) {
        try {
            log.info("Opening TXT file: {}", path);
            this.lines = Files.readAllLines(Paths.get(path));
            return new TxtDocument(path);
        } catch (IOException e) {
            log.error("Failed to open TXT file: {}", path, e);
            throw new RuntimeException("Failed to open TXT: " + path, e);
        }
    }

    @Override
    public BufferedImage renderPage(String path, int pageIndex) {
        log.info("Rendering page {} of TXT: {}", pageIndex, path);
        int width = 800, height = 1000;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.setColor(Color.BLACK);
        g.setFont(new Font("Monospaced", Font.PLAIN, 14));

        int start = pageIndex * LINES_PER_PAGE;
        int end = Math.min(start + LINES_PER_PAGE, lines.size());
        int y = 30;

        for (int i = start; i < end; i++) {
            g.drawString(lines.get(i), 10, y);
            y += 20;
        }

        g.dispose();
        return img;
    }

    @Override
    public Integer getPageCount(TxtDocument document) {
        int pages = (int) Math.ceil((double) lines.size() / LINES_PER_PAGE);
        log.info("TXT {} has {} pages", document.getPath(), pages);
        return pages;
    }

    @Override
    public TxtPage getPage(TxtDocument document, int pageNumber) {
        int start = pageNumber * LINES_PER_PAGE;
        int end = Math.min(start + LINES_PER_PAGE, lines.size());
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < end; i++) {
            sb.append(lines.get(i)).append("\n");
        }
        return new TxtPage(pageNumber, sb.toString());
    }

    @Override
    public void close(TxtDocument document) {
        log.info("Closing TXT file: {}", document.getPath());
        this.lines = null;
    }

    @Override
    public int getSymbolsCount(TxtDocument document, int pageNumber) {
        TxtPage page = getPage(document, pageNumber);
        int count = page.getContent().length();
        log.info("Symbols on page {} of TXT {}: {}", pageNumber, document.getPath(), count);
        return count;
    }

    @Override
    public String getFormat() {
        return "TXT";
    }

    @Override
    public BufferedImage renderPageScaled(String path, int pageIndex, float scale) {
        BufferedImage original = renderPage(path, pageIndex);
        int newWidth = (int) (original.getWidth() * scale);
        int newHeight = (int) (original.getHeight() * scale);
        BufferedImage scaled = new BufferedImage(newWidth, newHeight, original.getType());
        Graphics2D g = scaled.createGraphics();
        g.drawImage(original, 0, 0, newWidth, newHeight, null);
        g.dispose();
        return scaled;
    }

}
