package com.orderprocessing.notificationservice.mail;

import com.orderprocessing.notificationservice.model.MailKind;

import java.util.EnumSet;
import java.util.List;

public final class MailKindCheck {
    private MailKindCheck() {
    }

    public static boolean coversEveryKind(List<MailKindCount> counts) {
        if (counts == null) {
            return false;
        }
        EnumSet<MailKind> seen = EnumSet.noneOf(MailKind.class);
        counts.forEach(count -> seen.add(count.kind()));
        return seen.equals(EnumSet.allOf(MailKind.class));
    }
}
