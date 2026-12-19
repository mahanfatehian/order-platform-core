package com.orderprocessing.storeservice.exception;

import org.springframework.http.HttpStatus;

public class RankingClaimException extends DomainException {
    public RankingClaimException() {
        super(HttpStatus.BAD_REQUEST, "ranking_claim",
                "A public title cannot claim a ranking.");
    }
}
