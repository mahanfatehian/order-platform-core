package com.orderprocessing.webui.shop;

import java.util.List;

public record MailKindDesk(List<MailKindLine> lines) {
    public MailKindDesk {
        lines = lines == null ? List.of() : List.copyOf(lines);
        if (lines.size() != 5) {
            throw new IllegalArgumentException("The mail kind desk shows the five fact kinds");
        }
    }

    public long failed() {
        return lines.stream().mapToLong(MailKindLine::failed).sum();
    }
}

record MailKindLine(String kind, long sent, long failed) {
    MailKindLine {
        if (kind == null || kind.isBlank()) {
            throw new IllegalArgumentException("A mail kind line needs a kind");
        }
        if (sent < 0 || failed < 0) {
            throw new IllegalArgumentException("A mail kind line cannot be negative");
        }
    }

    long total() {
        return sent + failed;
    }
}
