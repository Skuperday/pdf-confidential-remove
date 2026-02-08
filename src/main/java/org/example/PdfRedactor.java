package org.example;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.TextPosition;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PdfRedactor {
    private static final int RENDER_DPI = 150;

    public void redact(Path input, Path output, RedactionRules rules) throws Exception {
        try (PDDocument document = Loader.loadPDF(input.toFile())) {
            List<RedactionArea> redactions = collectRedactions(document, rules);

            PDFRenderer renderer = new PDFRenderer(document);
            try (PDDocument outDoc = new PDDocument()) {
                for (int pageIndex = 0; pageIndex < document.getNumberOfPages(); pageIndex++) {
                    PDPage page = document.getPage(pageIndex);
                    PDRectangle box = page.getMediaBox();

                    BufferedImage image = renderer.renderImageWithDPI(pageIndex, RENDER_DPI, ImageType.RGB);
                    Graphics2D g = image.createGraphics();
                    try {
                        g.setColor(Color.BLACK);
                        for (RedactionArea area : redactions) {
                            if (area.pageIndex() != pageIndex) {
                                continue;
                            }
                            int x = Math.max(0, Math.round(area.x() * area.scale()));
                            int y = Math.max(0, Math.round(area.y() * area.scale()));
                            int w = Math.max(1, Math.round(area.w() * area.scale()));
                            int h = Math.max(1, Math.round(area.h() * area.scale()));
                            if (x + w > image.getWidth()) {
                                w = image.getWidth() - x;
                            }
                            if (y + h > image.getHeight()) {
                                h = image.getHeight() - y;
                            }
                            if (w > 0 && h > 0) {
                                g.fillRect(x, y, w, h);
                            }
                        }
                    } finally {
                        g.dispose();
                    }

                    PDImageXObject ximage = LosslessFactory.createFromImage(outDoc, image);
                    PDPage outPage = new PDPage(box);
                    outDoc.addPage(outPage);
                    try (PDPageContentStream cs = new PDPageContentStream(outDoc, outPage)) {
                        cs.drawImage(ximage, 0, 0, box.getWidth(), box.getHeight());
                    }
                }

                try (OutputStream out = Files.newOutputStream(output)) {
                    outDoc.save(out);
                }
            }
        }
    }

    private List<RedactionArea> collectRedactions(PDDocument document, RedactionRules rules) throws Exception {
        LineCollector collector = new LineCollector();
        collector.setSortByPosition(true);
        collector.getText(document);

        List<RedactionArea> result = new ArrayList<>();
        for (Map.Entry<Integer, List<Line>> entry : collector.getLinesPerPage().entrySet()) {
            int pageIndex = entry.getKey();
            for (Line line : entry.getValue()) {
                String text = line.text().toString();
                if (text.isEmpty()) {
                    continue;
                }
                List<Span> spans = rules.findSpans(text);
                for (Span span : spans) {
                    RedactionArea area = spanToArea(pageIndex, line.positions(), span);
                    if (area != null) {
                        result.add(area);
                    }
                }
            }
        }
        return result;
    }

    private RedactionArea spanToArea(int pageIndex, List<TextPosition> positions, Span span) {
        int start = Math.max(0, span.start());
        int end = Math.min(positions.size(), span.end());
        if (start >= end) {
            return null;
        }

        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxX = 0;
        float maxY = 0;

        for (int i = start; i < end; i++) {
            TextPosition p = positions.get(i);
            float x = p.getXDirAdj();
            float y = p.getYDirAdj() - p.getHeightDir();
            float w = p.getWidthDirAdj();
            float h = p.getHeightDir();

            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x + w);
            maxY = Math.max(maxY, y + h);
        }

        if (minX == Float.MAX_VALUE) {
            return null;
        }

        float scale = RENDER_DPI / 72.0f;
        return new RedactionArea(pageIndex, minX, minY, maxX - minX, maxY - minY, scale);
    }
}
