package com.lostfound.campus.service;
import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.*;
import com.lostfound.campus.web.ReportForm;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import java.time.*;
import java.util.*;

@Service
public class ReportService {
    private final ReportRepository reports; private final MasterOptionRepository options;
    private final ReportPhotoRepository photos; private final PhotoService images;
    private final MatchingService matching; private final Events events; private final Validator validator;
    private final ClaimRepository claims;
    public ReportService(ReportRepository reports, MasterOptionRepository options, ReportPhotoRepository photos,
                         PhotoService images, MatchingService matching, Events events, Validator validator, ClaimRepository claims) {
        this.reports=reports;this.options=options;this.photos=photos;this.images=images;this.matching=matching;this.events=events;this.validator=validator;
        this.claims=claims;
    }
    public Report get(Long id) { return reports.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)); }
    public boolean owns(Report report, Pengguna user) { return user!=null && report.getOwner().getIdPengguna().equals(user.getIdPengguna()); }
    public boolean manages(Report report, Pengguna user) { return user!=null && (user.isAdmin() || owns(report,user)); }
    public void requireVisible(Report report, Pengguna user) {
        boolean related = user!=null && report.getStatus()==ReportStatus.COMPLETED && claims.canReadClosedReport(report.getId(),user.getIdPengguna());
        if ((report.getStatus()==ReportStatus.CANCELLED || report.getStatus()==ReportStatus.COMPLETED) && !manages(report,user) && !related)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    private MasterOption option(Long id,String kind) {
        return options.findById(id).filter(o->o.isActive()&&o.getKind().equals(kind))
            .orElseThrow(()->new IllegalArgumentException("Pilih kategori dan lokasi yang aktif."));
    }
    @Transactional
    public Report save(Long id, ReportForm form, List<MultipartFile> files, Pengguna user) {
        if (user==null) throw new AccessDeniedException("Silakan masuk.");
        if (!validator.validate(form).isEmpty()) throw new IllegalArgumentException("Periksa isian laporan dan panjang deskripsi.");
        if (form.getOccurredAt().isAfter(LocalDateTime.now(ZoneId.of("Asia/Jakarta"))))
            throw new IllegalArgumentException("Waktu kejadian tidak boleh di masa depan.");
        if (form.getOccurredAt().isBefore(LocalDateTime.of(2000,1,1,0,0)))
            throw new IllegalArgumentException("Periksa kembali tahun kejadian.");
        List<byte[]> newPhotos=images.validate(files);
        Report report;
        if (id==null) { report=new Report(); report.setOwner(user); report.setKind(form.getKind()); }
        else {
            report=reports.lockById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
            if (!manages(report,user)) throw new AccessDeniedException("Laporan ini bukan milik Anda.");
            if (!report.isOpen()) throw new IllegalArgumentException("Laporan dalam proses klaim atau sudah ditutup tidak dapat diubah.");
            if (form.getVersion()==null || form.getVersion()!=report.getVersion()) throw new IllegalArgumentException("Laporan sudah berubah. Muat ulang halaman sebelum menyimpan.");
            if (form.getKind()!=report.getKind()) throw new IllegalArgumentException("Jenis laporan tidak dapat diubah.");
        }
        if (report.getKind()==ReportKind.FOUND && newPhotos.isEmpty() && (id==null || photos.idsForReport(id).isEmpty()))
            throw new IllegalArgumentException("Laporan penemuan wajib menyertakan minimal satu foto.");
        if (report.getKind()==ReportKind.FOUND && form.getStorageNote().isBlank())
            throw new IllegalArgumentException("Isi lokasi penyimpanan barang temuan.");
        report.setTitle(form.getTitle().strip()); report.setDescription(form.getDescription().strip());
        report.setCategory(option(form.getCategoryId(),"CATEGORY")); report.setLocation(option(form.getLocationId(),"LOCATION"));
        report.setLocationDetail(form.getLocationDetail().strip()); report.setColor(form.getColor().strip());
        report.setBrand(form.getBrand().strip()); report.setOccurredAt(form.getOccurredAt());
        report.setSecretDetail(form.getKind()==ReportKind.FOUND?form.getSecretDetail().strip():"");
        report.setStorageNote(form.getKind()==ReportKind.FOUND?form.getStorageNote().strip():"");
        reports.saveAndFlush(report);
        if (!newPhotos.isEmpty()) {
            for (Long photoId:photos.idsForReport(report.getId())) photos.deleteById(photoId);
            for (byte[] bytes:newPhotos) { ReportPhoto photo=new ReportPhoto(); photo.setReport(report);photo.setData(bytes);photos.save(photo); }
        }
        matching.refresh(report);
        events.log(user,id==null?"Membuat laporan":"Mengubah laporan","/laporan/"+report.getId());
        return report;
    }
    @Transactional public void cancel(Long id,Pengguna user) {
        Report report=reports.lockById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        if(!manages(report,user)) throw new AccessDeniedException("Laporan ini bukan milik Anda.");
        if(!report.isOpen()) throw new IllegalArgumentException("Hanya laporan yang belum dalam proses klaim yang dapat dibatalkan.");
        report.setStatus(ReportStatus.CANCELLED); matching.refresh(report);
        events.log(user,"Membatalkan laporan","/laporan/"+id);
    }
    public ReportForm form(Report report) {
        ReportForm f=new ReportForm(); f.setKind(report.getKind());f.setTitle(report.getTitle());f.setDescription(report.getDescription());
        f.setCategoryId(report.getCategory().getId()); f.setLocationId(report.getLocation().getId()); f.setLocationDetail(report.getLocationDetail());
        f.setColor(report.getColor()); f.setBrand(report.getBrand()); f.setSecretDetail(report.getSecretDetail());
        f.setStorageNote(report.getStorageNote()); f.setOccurredAt(report.getOccurredAt());f.setVersion(report.getVersion());return f;
    }
}
