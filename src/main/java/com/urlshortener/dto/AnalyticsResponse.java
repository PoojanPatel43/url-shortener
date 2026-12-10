package com.urlshortener.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResponse {

    private long totalClicks;
    private long uniqueVisitors;
    private long clicksLast24Hours;
    private long clicksLast7Days;
    private long clicksLast30Days;
    private List<DailyClicks> dailyClicks;
    private List<StatEntry> topCountries;
    private List<StatEntry> topBrowsers;
    private List<StatEntry> topDevices;
    private List<StatEntry> topOperatingSystems;
    private List<StatEntry> topReferers;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyClicks {
        private String date;
        private long clicks;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatEntry {
        private String name;
        private long count;
        private double percentage;
    }
}
