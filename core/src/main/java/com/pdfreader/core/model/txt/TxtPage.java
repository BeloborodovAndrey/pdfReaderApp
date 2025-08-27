package com.pdfreader.core.model.txt;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TxtPage {

    private Integer pageNumber;

    private String content;

}
