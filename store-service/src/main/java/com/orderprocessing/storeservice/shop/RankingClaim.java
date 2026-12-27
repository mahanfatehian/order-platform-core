package com.orderprocessing.storeservice.shop;

import java.util.List;
import java.util.Locale;

/**
 * A public title cannot claim a ranking. The check is a word list, not a score.
 */
public final class RankingClaim {
    private static final List<String> CLAIMS = List.of(
            "#1",
            "number one",
            "no. 1",
            "no.1",
            "best seller",
            "best-seller",
            "top rated",
            "top-rated",
            "ranked",
            "award winning",
            "award-winning"
    );

    private RankingClaim() {
    }

    public static boolean claimsRanking(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        String folded = text.toLowerCase(Locale.ROOT);
        return CLAIMS.stream().anyMatch(folded::contains);
    }
}
