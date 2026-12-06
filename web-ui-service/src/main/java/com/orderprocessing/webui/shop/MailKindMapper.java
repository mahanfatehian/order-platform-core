package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.MailKindCountView;

import java.util.ArrayList;
import java.util.List;

public final class MailKindMapper {
    static final List<String> KINDS = List.of("CONFIRMED", "SHIPPED", "DELIVERED", "FAILED", "REFUND");

    private MailKindMapper() {
    }

    public static MailKindDesk toDesk(List<MailKindCountView> counts) {
        List<MailKindLine> lines = new ArrayList<>();
        for (String kind : KINDS) {
            MailKindCountView found = find(counts, kind);
            lines.add(new MailKindLine(kind, found == null ? 0 : found.sent(), found == null ? 0 : found.failed()));
        }
        return new MailKindDesk(lines);
    }

    private static MailKindCountView find(List<MailKindCountView> counts, String kind) {
        if (counts == null) {
            return null;
        }
        return counts.stream().filter(count -> count != null && kind.equals(count.kind())).findFirst().orElse(null);
    }
}
