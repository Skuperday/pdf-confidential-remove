package org.example;

import org.apache.pdfbox.text.TextPosition;

import java.util.ArrayList;
import java.util.List;

public class Line {
    private final float y;
    private final StringBuilder text = new StringBuilder();
    private final List<TextPosition> positions = new ArrayList<>();

    public Line(float y) {
        this.y = y;
    }

    public float y() {
        return y;
    }

    public StringBuilder text() {
        return text;
    }

    public List<TextPosition> positions() {
        return positions;
    }
}
