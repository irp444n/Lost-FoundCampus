package com.lostfound.campus.service;
import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.*;

@Service
public class MatchingService {
    public record Score(int value, String reasons) {}
    private final ReportRepository reports; private final MatchSuggestionRepository matches;
    private final Events events; private final int threshold;
    private final RuangDiskusi diskusi;
    public MatchingService(ReportRepository reports, MatchSuggestionRepository matches, Events events,
                           @Value("${app.match-threshold:50}") int threshold,RuangDiskusi diskusi) {
        this.reports=reports; this.matches=matches; this.events=events; this.threshold=threshold;
        this.diskusi=diskusi;
        if (threshold<0 || threshold>100) throw new IllegalArgumentException("MATCH_THRESHOLD harus 0–100.");
    }
    public Score score(Report lost, Report found) {
        if (lost.getKind()!=ReportKind.LOST || found.getKind()!=ReportKind.FOUND || !lost.isOpen() || !found.isOpen()

            || lost.getOwner().getIdPengguna().equals(found.getOwner().getIdPengguna())
            || found.getOccurredAt().isBefore(lost.getOccurredAt())) return new Score(0,"");
        var hasil=com.lostfound.util.AturanCocok.bandingkan(lost.getTitle(),found.getTitle(),
            lost.getCategory().getId().equals(found.getCategory().getId()),
            lost.getLocation().getId().equals(found.getLocation().getId()),
            lost.getOccurredAt().toLocalDate(),found.getOccurredAt().toLocalDate());
        return new Score(hasil.skor(),hasil.alasan());
    }
    public void refresh(Report report) { refresh(report,true); }
    void refresh(Report report,boolean notify) {
        matches.deleteByLostIdOrFoundId(report.getId(),report.getId());
        matches.flush();
        if (!report.isOpen()) return;
        ReportKind opposite=report.getKind()==ReportKind.LOST?ReportKind.FOUND:ReportKind.LOST;
        var candidates=reports.findByKindAndStatus(opposite,ReportStatus.OPEN);
        record Candidate(Report lost,Report found,Score score) {}
        candidates.stream().map(other -> {
            Report lost=report.getKind()==ReportKind.LOST?report:other, found=report.getKind()==ReportKind.FOUND?report:other;
            return new Candidate(lost,found,score(lost,found));
        }).filter(c -> 100*c.score().value()>=6*threshold && c.score().value()>0)
          .sorted(Comparator.comparingInt((Candidate c)->c.score().value()).reversed()).limit(10)
          .forEach(c -> {
              MatchSuggestion m=new MatchSuggestion(); m.setLost(c.lost()); m.setFound(c.found());
              m.setScore(c.score().value()); m.setReasons(c.score().reasons()); matches.save(m);
              long ruangId=diskusi.pastikan(c.lost(),c.found());
              if (!notify) return;
              events.notify(c.lost().getOwner(),"Ada saran kecocokan untuk "+c.lost().getCode()+". Diskusikan ciri barang dengan penemu.","/diskusi/"+ruangId);
              events.notify(c.found().getOwner(),"Ada saran kecocokan untuk "+c.found().getCode()+". Diskusikan ciri barang dengan pemilik.","/diskusi/"+ruangId);
          });
    }
}
