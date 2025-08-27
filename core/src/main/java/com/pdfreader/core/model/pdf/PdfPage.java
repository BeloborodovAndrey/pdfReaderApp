package com.pdfreader.core.model.pdf;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PdfPage {

    private Integer pageNumber;

    private byte[] renderedImage;

}
