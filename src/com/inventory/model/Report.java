package com.inventory.model;

import java.util.Date;

public class Report {
    private int reportId;
    private String reportType;
    private Date generatedDate;
    private String content;

    public Report(int reportId, String reportType, Date generatedDate, String content) {
        this.reportId = reportId;
        this.reportType = reportType;
        this.generatedDate = generatedDate;
        this.content = content;
    }

    public int getReportId() { return reportId; }
    public String getReportType() { return reportType; }
    public Date getGeneratedDate() { return generatedDate; }
    public String getContent() { return content; }
}
