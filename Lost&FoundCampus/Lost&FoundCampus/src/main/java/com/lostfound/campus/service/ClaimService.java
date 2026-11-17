package com.lostfound.campus.service;
import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.*;

@Service
public class ClaimService {
    private final ClaimRepository claims; private final ReportRepository reports;
    private final Accounts accounts; private final Events events;
    public ClaimService(ClaimRepository claims,ReportRepository reports,Accounts accounts,Events events) {
        this.claims=claims;this.reports=reports;this.accounts=accounts;this.events=events;
    }
    private Report lock(Long id) { return reports.lockById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)); }
    public Claim get(Long id) { return claims.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)); }
    public void requireVisible(Claim claim,Pengguna user) {
        if (user==null || (!user.isAdmin() && !claim.getLost().getOwner().getIdPengguna().equals(user.getIdPengguna())
            && !claim.getFound().getOwner().getIdPengguna().equals(user.getIdPengguna()))) throw new AccessDeniedException("Anda tidak memiliki akses ke klaim ini.");
    }
    @Transactional public Claim submit(Long lostId,Long foundId,String evidence,Pengguna user) {
        if(user==null || user.isAdmin()) throw new AccessDeniedException("Klaim hanya dapat diajukan oleh pelapor kehilangan.");
        if(lostId==null || foundId==null || lostId.equals(foundId)) throw new IllegalArgumentException("Pilih laporan kehilangan dan penemuan yang berbeda.");
        if(evidence==null || evidence.strip().length()<30 || evidence.strip().length()>2000)
            throw new IllegalArgumentException("Uraian bukti kepemilikan harus 30–2000 karakter.");
        // Always lock report rows in ascending ID order, including across competing claims.
        Report first=lock(Math.min(lostId,foundId)), second=lock(Math.max(lostId,foundId));
        Report lost=first.getId().equals(lostId)?first:second, found=first.getId().equals(foundId)?first:second;
        if(!lost.getOwner().getIdPengguna().equals(user.getIdPengguna())) throw new AccessDeniedException("Laporan kehilangan harus milik Anda.");
        if(lost.getKind()!=ReportKind.LOST || found.getKind()!=ReportKind.FOUND
            || found.getOwner().getIdPengguna().equals(user.getIdPengguna())) throw new IllegalArgumentException("Pasangan laporan tidak valid.");
        if(!lost.isOpen() || !found.isOpen()) throw new IllegalArgumentException("Salah satu laporan sedang diproses atau sudah ditutup.");
        if(claims.existsByLostIdAndFoundId(lostId,foundId)) throw new IllegalArgumentException("Pasangan ini sudah pernah diklaim. Hubungi petugas untuk peninjauan.");
        Claim c=new Claim(); c.setLost(lost);c.setFound(found);c.setEvidence(evidence.strip());
        lost.setStatus(ReportStatus.IN_REVIEW); found.setStatus(ReportStatus.IN_REVIEW);
        claims.saveAndFlush(c);
        notifyBoth(c,"Klaim "+c.getCode()+" menunggu verifikasi petugas.");
        events.log(user,"Mengajukan klaim","/klaim/"+c.getId()); return c;
    }
    @Transactional public void act(Long id,String action,String note,String recipient,Pengguna user) {
        Claim c=claims.lockById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        lock(Math.min(c.getLost().getId(),c.getFound().getId())); lock(Math.max(c.getLost().getId(),c.getFound().getId()));
        note=note==null?"":note.strip(); recipient=recipient==null?"":recipient.strip();
        if(note.length()>1000 || recipient.length()>100) throw new IllegalArgumentException("Catatan maksimal 1000 karakter dan nama penerima maksimal 100 karakter.");
        if("cancel".equals(action)) {
            if(user==null || !c.getLost().getOwner().getIdPengguna().equals(user.getIdPengguna())) throw new AccessDeniedException("Hanya pengaju yang dapat membatalkan klaim.");
            if(c.getStatus()!=ClaimStatus.PENDING) throw new IllegalArgumentException("Klaim yang sudah diproses tidak dapat dibatalkan.");
            c.setStatus(ClaimStatus.CANCELLED);
            reopen(c);
        } else {
            accounts.admin(user);
            if("complete".equals(action)) {
                if(c.getStatus()!=ClaimStatus.APPROVED) throw new IllegalArgumentException("Klaim harus disetujui sebelum serah terima.");
                if(recipient.isBlank()) throw new IllegalArgumentException("Nama penerima barang wajib diisi.");
                c.setRecipient(recipient); c.setCompletedAt(now()); c.setStatus(ClaimStatus.COMPLETED);
                c.getLost().setStatus(ReportStatus.COMPLETED);c.getFound().setStatus(ReportStatus.COMPLETED);
            } else {
                if(c.getStatus()!=ClaimStatus.PENDING) throw new IllegalArgumentException("Klaim ini sudah diproses. Muat ulang halaman.");
                if("approve".equals(action)) c.setStatus(ClaimStatus.APPROVED);
                else if("reject".equals(action)) {
                    if(note.isBlank()) throw new IllegalArgumentException("Alasan penolakan wajib diisi.");
                    c.setStatus(ClaimStatus.REJECTED);reopen(c);
                } else throw new IllegalArgumentException("Tindakan tidak dikenal.");
                c.setReviewer(user); c.setReviewedAt(now()); c.setNote(note);
            }
        }
        notifyBoth(c,"Status klaim "+c.getCode()+": "+c.getStatus().getLabel()+".");
        events.log(user,"Klaim: "+c.getStatus().getLabel(),"/klaim/"+id);
    }
    private LocalDateTime now() { return LocalDateTime.now(ZoneId.of("Asia/Jakarta")); }
    private void reopen(Claim c) { c.getLost().setStatus(ReportStatus.OPEN);c.getFound().setStatus(ReportStatus.OPEN); }
    private void notifyBoth(Claim c,String message) {
        events.notify(c.getLost().getOwner(),message,"/klaim/"+c.getId());
        events.notify(c.getFound().getOwner(),message,"/klaim/"+c.getId());
    }
}
