package com.orderprocessing.webui.dto;

public record MailCountsView(long sent, long failed) {
    public MailCountsView {
        if (sent < 0 || failed < 0) {
            throw new IllegalArgumentException("Mail counts cannot be negative");
        }
    }

    public long recorded() {
        return sent + failed;
    }
}
