package com.example.competitor.change;

import com.github.difflib.patch.AbstractDelta;
import com.github.difflib.patch.Chunk;
import com.github.difflib.patch.DeltaType;
import com.github.difflib.patch.Patch;

import java.util.ArrayList;
import java.util.List;

final class DiffHtmlRenderer {

    private DiffHtmlRenderer() {
    }

    static String render(Patch<String> patch) {
        StringBuilder html = new StringBuilder();
        html.append("<div class=\"diff-view\">");

        for (AbstractDelta<String> delta : patch.getDeltas()) {
            switch (delta.getType()) {
                case DELETE -> appendChunk(html, "del", delta.getSource().getLines());
                case INSERT -> appendChunk(html, "ins", delta.getTarget().getLines());
                case CHANGE -> {
                    appendChunk(html, "del", delta.getSource().getLines());
                    appendChunk(html, "ins", delta.getTarget().getLines());
                }
                case EQUAL -> appendChunk(html, "same", delta.getSource().getLines());
            }
        }

        html.append("</div>");
        return html.toString();
    }

    private static void appendChunk(StringBuilder html, String cssClass, List<String> lines) {
        for (String line : lines) {
            html.append("<div class=\"diff-line diff-")
                    .append(cssClass)
                    .append("\">")
                    .append(escapeHtml(line))
                    .append("</div>");
        }
    }

    static Patch<String> filterNoise(Patch<String> patch) {
        Patch<String> filtered = new Patch<>();
        for (AbstractDelta<String> delta : patch.getDeltas()) {
            if (delta.getType() == DeltaType.EQUAL) {
                filtered.addDelta(delta);
                continue;
            }

            List<String> sourceLines = delta.getSource() != null
                    ? new ArrayList<>(delta.getSource().getLines())
                    : List.of();
            List<String> targetLines = delta.getTarget() != null
                    ? new ArrayList<>(delta.getTarget().getLines())
                    : List.of();

            sourceLines.removeIf(NoiseFilter::isNoiseLine);
            targetLines.removeIf(NoiseFilter::isNoiseLine);

            if (sourceLines.isEmpty() && targetLines.isEmpty()) {
                continue;
            }

            filtered.addDelta(rebuildDelta(delta.getType(), sourceLines, targetLines));
        }
        return filtered;
    }

    private static AbstractDelta<String> rebuildDelta(DeltaType type, List<String> sourceLines, List<String> targetLines) {
        Chunk<String> source = new Chunk<>(0, sourceLines);
        Chunk<String> target = new Chunk<>(0, targetLines);
        return switch (type) {
            case DELETE -> new com.github.difflib.patch.DeleteDelta<>(source, target);
            case INSERT -> new com.github.difflib.patch.InsertDelta<>(source, target);
            case CHANGE -> new com.github.difflib.patch.ChangeDelta<>(source, target);
            case EQUAL -> new com.github.difflib.patch.EqualDelta<>(source, target);
        };
    }

    private static String escapeHtml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
