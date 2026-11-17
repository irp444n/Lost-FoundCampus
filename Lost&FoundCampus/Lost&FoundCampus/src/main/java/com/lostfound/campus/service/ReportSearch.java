package com.lostfound.campus.service;
import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.ReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.*;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.*;

@Service
public class ReportSearch {
    private final ReportRepository reports;
    public ReportSearch(ReportRepository reports) { this.reports=reports; }
    public Page<Report> search(String query, ReportKind kind, Long category, Long location,
                               LocalDate from, LocalDate to, ReportStatus status, Long owner, boolean all,
                               int page, String order) {
        if(query.length()>100) throw new IllegalArgumentException("Kata pencarian maksimal 100 karakter.");
        if(from!=null && to!=null && from.isAfter(to)) throw new IllegalArgumentException("Tanggal awal harus sebelum tanggal akhir.");
        Sort.Direction direction="oldest".equals(order)?Sort.Direction.ASC:Sort.Direction.DESC;
        return reports.findAll((root,criteria,cb)-> {
            List<Predicate> p=new ArrayList<>();
            if(!all) p.add(root.get("status").in(ReportStatus.OPEN,ReportStatus.IN_REVIEW));
            if(owner!=null) p.add(cb.equal(root.get("owner").get("idPengguna"),owner));
            if(kind!=null) p.add(cb.equal(root.get("kind"),kind));
            if(status!=null) p.add(cb.equal(root.get("status"),status));
            if(category!=null) p.add(cb.equal(root.get("category").get("id"),category));
            if(location!=null) p.add(cb.equal(root.get("location").get("id"),location));
            if(from!=null) p.add(cb.greaterThanOrEqualTo(root.get("occurredAt"),from.atStartOfDay()));
            if(to!=null) p.add(cb.lessThan(root.get("occurredAt"),to.plusDays(1).atStartOfDay()));
            if(!query.isBlank()) {
                String pattern="%"+query.strip().toLowerCase(Locale.ROOT).replace("\\","\\\\").replace("%","\\%").replace("_","\\_")+"%";
                p.add(cb.or(cb.like(cb.lower(root.get("title")),pattern,'\\'),cb.like(cb.lower(root.get("description")),pattern,'\\')));
            }
            return cb.and(p.toArray(Predicate[]::new));
        },PageRequest.of(Math.max(0,page),12,Sort.by(direction,"createdAt").and(Sort.by(direction,"id"))));
    }
}
