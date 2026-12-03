package vn.rikkei.libra.ai;

import java.util.List;

public record RecommendationResponse(
        String query,
        List<RecommendationItem> items,
        String model
) {
    public record RecommendationItem(
            Long bookId,
            String title,
            String author,
            String reason
    ) {
    }
}
