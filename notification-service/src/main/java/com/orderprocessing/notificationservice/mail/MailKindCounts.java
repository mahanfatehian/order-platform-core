package com.orderprocessing.notificationservice.mail;

import com.orderprocessing.notificationservice.model.MailKind;
import com.orderprocessing.notificationservice.model.MailStatus;
import com.orderprocessing.notificationservice.repository.MailSendRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class MailKindCounts {
    private final MailSendRepository sends;

    public MailKindCounts(MailSendRepository sends) {
        this.sends = sends;
    }

    @Transactional(readOnly = true)
    public List<MailKindCount> all() {
        return Arrays.stream(MailKind.values())
                .map(kind -> new MailKindCount(kind,
                        sends.countByKindAndStatus(kind, MailStatus.SENT),
                        sends.countByKindAndStatus(kind, MailStatus.FAILED)))
                .toList();
    }
}
