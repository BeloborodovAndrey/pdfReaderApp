package com.pdfreader.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SearchResult {

    private Integer pageNumber;

    private Integer startIndex;

    private Integer endIndex;

    private String snippet;

}
