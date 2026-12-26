package com.javasecuritylab.security.jwt;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Codec JSON minimal : objets plats contenant des chaînes simples et des entiers. */
public class JsonCodec {
    private static final String PAIR = "\"([A-Za-z_]+)\":(?:\"([A-Za-z0-9_.\\- ]*)\"|(\\d{1,18}))";
    private static final Pattern OBJECT = Pattern.compile("\\{" + PAIR + "(?:," + PAIR + ")*}");
    private static final Pattern PAIRS = Pattern.compile(PAIR);

    public String write(Map<String, Object> values) {
        return values.entrySet().stream().map(e -> {
            Object v = e.getValue();
            String json = v instanceof Number ? v.toString() : "\"" + v + "\"";
            return "\"" + e.getKey() + "\":" + json;
        }).collect(Collectors.joining(",", "{", "}"));
    }

    public Map<String, String> read(String json) {
        if (!OBJECT.matcher(json).matches()) {
            throw new IllegalArgumentException("JSON non pris en charge");
        }
        Map<String, String> values = new LinkedHashMap<>();
        Matcher m = PAIRS.matcher(json);
        while (m.find()) {
            values.put(m.group(1), m.group(2) != null ? m.group(2) : m.group(3));
        }
        return values;
    }
}
