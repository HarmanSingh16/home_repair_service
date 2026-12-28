package edu.sst.homerepairservicehub.dto;

import java.util.List;

final class RequestText {
    private RequestText() {}

    static String trim(String value) {
        return value == null ? null : value.trim();
    }

    static List<String> trimTags(List<String> tags) {
        return tags == null ? null : tags.stream().map(RequestText::trim).toList();
    }
}
