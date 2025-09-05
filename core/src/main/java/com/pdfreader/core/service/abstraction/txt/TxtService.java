package com.pdfreader.core.service.abstraction.txt;

import com.pdfreader.core.model.txt.TxtDocument;
import com.pdfreader.core.model.txt.TxtPage;
import com.pdfreader.core.service.abstraction.DocumentService;

import java.awt.image.BufferedImage;

public interface TxtService extends DocumentService<TxtDocument> {


    TxtPage getPage(TxtDocument document, int pageNumber);

    @Override
    BufferedImage renderPageScaled(String path, int pageIndex, float scale);

}
