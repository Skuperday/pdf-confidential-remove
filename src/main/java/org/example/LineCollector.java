package org.example;

import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LineCollector extends PDFTextStripper {
    private static final float LINE_MERGE_TOLERANCE = 2.0f;

    private int currentPageIndex = -1;
    private final Map<Integer, List<Line>> linesPerPage = new HashMap<>();

    public LineCollector() throws IOException {
        super();
    }

    public Map<Integer, List<Line>> getLinesPerPage() {
        return linesPerPage;
    }

    @Override
    protected void startPage(PDPage page) throws IOException {
        super.startPage(page);
        currentPageIndex++;
        linesPerPage.putIfAbsent(currentPageIndex, new ArrayList<>());
    }

    @Override
    protected void writeString(String text, List<TextPosition> textPositions) throws IOException {
        List<Line> lines = linesPerPage.get(currentPageIndex);
        for (TextPosition position : textPositions) {
            String unicode = position.getUnicode();
            if (unicode == null || unicode.isEmpty()) {
                continue;
            }
            float y = position.getYDirAdj();
            Line line = findLine(lines, y);
            line.text().append(unicode);
            line.positions().add(position);
        }
    }

    private Line findLine(List<Line> lines, float y) {
        for (Line line : lines) {
            if (Math.abs(line.y() - y) <= LINE_MERGE_TOLERANCE) {
                return line;
            }
        }
        Line line = new Line(y);
        lines.add(line);
        return line;
    }
}
