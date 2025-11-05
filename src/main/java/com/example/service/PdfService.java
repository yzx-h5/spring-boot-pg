package com.example.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.graphics.color.PDColor;
import org.apache.pdfbox.pdmodel.graphics.color.PDColorSpace;
import org.apache.pdfbox.pdmodel.graphics.state.RenderingMode;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
public class PdfService {

    /**
     * 从 PDF 文件中提取文本及样式信息
     */
    public Map<String, Object> extractPdfContent(InputStream pdfInputStream) throws IOException {
        Map<String, Object> response = new HashMap<>();

        try (PDDocument document = PDDocument.load(pdfInputStream)) {
            EnhancedPDFTextStripper textStripper = new EnhancedPDFTextStripper();
            textStripper.getText(document);

            response.put("textResults", textStripper.results);
            response.put("debugInfo", textStripper.debugInfo);
            response.put("colorStatistics", textStripper.getColorStatistics());
        }

        return response;
    }

    /**
     * 增强的 PDF 文本提取器，支持样式和颜色信息提取
     */
    static class EnhancedPDFTextStripper extends PDFTextStripper {
        List<Map<String, Object>> results = new ArrayList<>();
        List<String> debugInfo = new ArrayList<>();
        private final List<CharStyle> charStyles = new ArrayList<>();
        private int styleIndex = 0;
        private int totalCharsProcessed = 0;
        private final Map<String, Integer> colorCounts = new HashMap<>();

        EnhancedPDFTextStripper() throws IOException {
            super();
            setSortByPosition(true);
        }

        private static class CharStyle {
            String color;
            String strokeColor;
            float fontSize;
            boolean isBold;
            String renderingMode;
            String unicode;
            String debugInfo;

            CharStyle(String color, String strokeColor, float fontSize, boolean isBold,
                      String renderingMode, String unicode, String debugInfo) {
                this.color = color;
                this.strokeColor = strokeColor;
                this.fontSize = fontSize;
                this.isBold = isBold;
                this.renderingMode = renderingMode;
                this.unicode = unicode;
                this.debugInfo = debugInfo;
            }
        }

        @Override
        protected void processTextPosition(TextPosition text) {
            totalCharsProcessed++;
            String fillColor = "#000000";
            String strokeColor = "#000000";
            String renderingModeStr = "FILL";
            StringBuilder debug = new StringBuilder();

            try {
                if (getGraphicsState() != null) {
                    PDColor nonStrokingColor = getGraphicsState().getNonStrokingColor();
                    if (nonStrokingColor != null) {
                        fillColor = convertPDColorToHex(nonStrokingColor);
                        debug.append("Fill=").append(fillColor).append("; ");

                        String colorSpaceName = nonStrokingColor.getColorSpace().getName();
                        debug.append("FillSpace=").append(colorSpaceName).append("; ");

                        float[] components = nonStrokingColor.getComponents();
                        debug.append("FillComponents=[");
                        for (int i = 0; i < components.length; i++) {
                            debug.append(String.format("%.3f", components[i]));
                            if (i < components.length - 1) debug.append(",");
                        }
                        debug.append("]; ");
                    }

                    PDColor strokingColor = getGraphicsState().getStrokingColor();
                    if (strokingColor != null) {
                        strokeColor = convertPDColorToHex(strokingColor);
                        debug.append("Stroke=").append(strokeColor).append("; ");

                        String colorSpaceName = strokingColor.getColorSpace().getName();
                        debug.append("StrokeSpace=").append(colorSpaceName).append("; ");
                    }

                    RenderingMode renderingMode = getGraphicsState().getTextState().getRenderingMode();
                    renderingModeStr = renderingMode.name();
                    debug.append("RenderMode=").append(renderingModeStr).append("; ");

                    String finalColor = switch (renderingMode) {
                        case STROKE -> strokeColor;
                        case NEITHER -> "transparent";
                        case FILL, FILL_STROKE, FILL_CLIP, STROKE_CLIP, FILL_STROKE_CLIP, NEITHER_CLIP -> fillColor;
                    };

                    fillColor = finalColor;
                    debug.append("FinalColor=").append(finalColor).append("; ");
                }

                if (text.getFont() != null) {
                    debug.append("Font=").append(text.getFont().getName()).append("; ");
                }

            } catch (Exception e) {
                debug.append("ERROR: ").append(e.getMessage()).append("; ");
            }

            colorCounts.put(fillColor, colorCounts.getOrDefault(fillColor, 0) + 1);

            if (totalCharsProcessed <= 200) {
                debugInfo.add(String.format("字符#%d '%s': %s",
                        totalCharsProcessed, text.getUnicode(), debug));
            }

            float fontSize = text.getFontSizeInPt();
            boolean isBold = isBoldFont(text);

            charStyles.add(new CharStyle(fillColor, strokeColor, fontSize, isBold,
                    renderingModeStr, text.getUnicode(), debug.toString()));

            super.processTextPosition(text);
        }

        private String convertPDColorToHex(PDColor pdColor) {
            try {
                if (pdColor == null) return "#000000";

                PDColorSpace colorSpace = pdColor.getColorSpace();
                float[] components = pdColor.getComponents();
                String colorSpaceName = colorSpace.getName();

                int r = 0, g = 0, b = 0;

                try {
                    float[] rgb = colorSpace.toRGB(components);
                    if (rgb != null && rgb.length >= 3) {
                        r = Math.max(0, Math.min(255, Math.round(rgb[0] * 255)));
                        g = Math.max(0, Math.min(255, Math.round(rgb[1] * 255)));
                        b = Math.max(0, Math.min(255, Math.round(rgb[2] * 255)));

                        if (r != 0 || g != 0 || b != 0) {
                            return String.format("#%02X%02X%02X", r, g, b);
                        }
                    }
                } catch (Exception ignored) {
                }

                switch (colorSpaceName) {
                    case "DeviceGray":
                        if (components.length >= 1) {
                            int gray = Math.round(components[0] * 255);
                            r = g = b = Math.max(0, Math.min(255, gray));
                        }
                        break;

                    case "DeviceRGB":
                        if (components.length >= 3) {
                            r = Math.max(0, Math.min(255, Math.round(components[0] * 255)));
                            g = Math.max(0, Math.min(255, Math.round(components[1] * 255)));
                            b = Math.max(0, Math.min(255, Math.round(components[2] * 255)));
                        }
                        break;

                    case "DeviceCMYK":
                        if (components.length >= 4) {
                            float c = components[0];
                            float m = components[1];
                            float y = components[2];
                            float k = components[3];

                            r = Math.max(0, Math.min(255, Math.round(255 * (1 - c) * (1 - k))));
                            g = Math.max(0, Math.min(255, Math.round(255 * (1 - m) * (1 - k))));
                            b = Math.max(0, Math.min(255, Math.round(255 * (1 - y) * (1 - k))));
                        }
                        break;

                    default:
                        break;
                }

                return String.format("#%02X%02X%02X", r, g, b);

            } catch (Exception e) {
                return "#000000";
            }
        }

        private boolean isBoldFont(TextPosition text) {
            try {
                if (text.getFont() != null && text.getFont().getName() != null) {
                    String fontName = text.getFont().getName().toLowerCase();
                    return fontName.contains("bold") || fontName.contains("black") ||
                            fontName.contains("heavy") || fontName.contains("semibold") ||
                            fontName.contains("extrabold");
                }
            } catch (Exception ignored) {
            }
            return false;
        }

        @Override
        protected void writeString(String string, List<TextPosition> textPositions) {
            if (string.trim().isEmpty()) {
                styleIndex += textPositions.size();
                return;
            }

            StringBuilder textBuilder = new StringBuilder();
            Boolean currentBold = null;
            Float currentFontSize = null;
            String currentColor = null;
            String currentRenderingMode = null;

            for (TextPosition tp : textPositions) {
                CharStyle style = styleIndex < charStyles.size() ?
                        charStyles.get(styleIndex) :
                        new CharStyle("#000000", "#000000", tp.getFontSizeInPt(), false, "FILL", tp.getUnicode(), "");
                styleIndex++;

                boolean needNewSegment = currentBold != null &&
                        (style.isBold != currentBold ||
                                (currentFontSize != null && Math.abs(style.fontSize - currentFontSize) > 0.1) ||
                                !Objects.equals(style.color, currentColor) ||
                                !Objects.equals(style.renderingMode, currentRenderingMode));

                if (needNewSegment) {
                    addTextSegment(textBuilder.toString(), currentBold, currentFontSize,
                            currentColor, currentRenderingMode);
                    textBuilder.setLength(0);
                }

                textBuilder.append(tp.getUnicode());
                currentBold = style.isBold;
                currentFontSize = style.fontSize;
                currentColor = style.color;
                currentRenderingMode = style.renderingMode;
            }

            if (!textBuilder.isEmpty()) {
                addTextSegment(textBuilder.toString(), currentBold, currentFontSize,
                        currentColor, currentRenderingMode);
            }
        }

        private void addTextSegment(String text, Boolean bold, Float fontSize,
                                     String color, String renderingMode) {
            if (text.isEmpty()) return;

            Map<String, Object> item = new HashMap<>();
            item.put("text", text);
            item.put("bold", bold != null ? bold : false);
            item.put("fontSize", fontSize != null ? fontSize : 0.0f);
            item.put("color", color != null ? color : "#000000");
            item.put("renderingMode", renderingMode != null ? renderingMode : "FILL");
            results.add(item);
        }

        @Override
        protected void endPage(PDPage page) throws IOException {
            super.endPage(page);
            charStyles.clear();
            styleIndex = 0;
        }

        @Override
        protected void startDocument(PDDocument document) throws IOException {
            super.startDocument(document);
            results.clear();
            charStyles.clear();
            styleIndex = 0;
            debugInfo.clear();
            colorCounts.clear();
            debugInfo.add("=== 开始处理PDF ===");
        }

        @Override
        protected void endDocument(PDDocument document) throws IOException {
            super.endDocument(document);
            debugInfo.add("=== PDF处理完成 ===");
            debugInfo.add(String.format("总字符数: %d", totalCharsProcessed));
            debugInfo.add("颜色统计:");

            List<Map.Entry<String, Integer>> sortedColors = new ArrayList<>(colorCounts.entrySet());
            sortedColors.sort((a, b) -> b.getValue().compareTo(a.getValue()));

            for (Map.Entry<String, Integer> entry : sortedColors) {
                debugInfo.add(String.format("  %s: %d 个字符 (%.2f%%)",
                        entry.getKey(), entry.getValue(),
                        entry.getValue() * 100.0 / totalCharsProcessed));
            }
        }

        public Map<String, Object> getColorStatistics() {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalCharacters", totalCharsProcessed);
            stats.put("uniqueColors", colorCounts.size());
            stats.put("colorCounts", colorCounts);
            return stats;
        }
    }
}

