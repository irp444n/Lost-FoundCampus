package com.lostfound.campus.service;

import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PembaruanSaran implements ApplicationRunner {
    private final JdbcTemplate database;
    private final ReportRepository reports;
    private final MatchSuggestionRepository matches;
    private final MatchingService matching;

    public PembaruanSaran(JdbcTemplate database, ReportRepository reports,
                          MatchSuggestionRepository matches, MatchingService matching) {
        this.database=database;
        this.reports=reports;
        this.matches=matches;
        this.matching=matching;
    }

    @Override @Transactional
    public void run(ApplicationArguments args) {
        Integer versi=database.queryForObject("SELECT versi FROM versi_pencocokan WHERE id=1 FOR UPDATE",Integer.class);
        if (Integer.valueOf(1).equals(versi)) return;
        matches.deleteAllInBatch();
        for (Report r:reports.findByKindAndStatus(ReportKind.LOST,ReportStatus.OPEN))
            matching.refresh(r,false);
        database.update("UPDATE versi_pencocokan SET versi=1 WHERE id=1");
    }
}
