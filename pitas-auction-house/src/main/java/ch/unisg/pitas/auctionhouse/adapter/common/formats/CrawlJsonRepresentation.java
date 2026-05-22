package ch.unisg.pitas.auctionhouse.adapter.common.formats;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CrawlJsonRepresentation {

    public static final String MEDIA_TYPE = "application/crawl+json";

    private String seedURL;

    @NotNull
    private String category;

    public CrawlJsonRepresentation(@NotNull String category) {
        this.seedURL = null;
        this.category = category.trim();
    }

    public CrawlJsonRepresentation(String seedURL, @NotNull String category) {
        this.seedURL = (seedURL != null && !seedURL.isEmpty()) ? seedURL.trim() : null;
        this.category = category.trim();
    }

}
