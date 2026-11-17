package com.lostfound.campus.controller;
import com.lostfound.campus.service.Accounts;
import com.lostfound.campus.repository.*;
import com.lostfound.campus.model.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

@ControllerAdvice
public class CommonAdvice {
    private final Accounts accounts; private final NotificationRepository notifications; private final MasterOptionRepository options;
    public CommonAdvice(Accounts accounts,NotificationRepository notifications,MasterOptionRepository options) {
        this.accounts=accounts;this.notifications=notifications;this.options=options;
    }
    @ModelAttribute public void common(Authentication auth,Model model) {
        Pengguna user=accounts.optional(auth);model.addAttribute("viewer",user);
        model.addAttribute("unread",user==null?0:notifications.countByUserIdPenggunaAndReadFalse(user.getIdPengguna()));
        model.addAttribute("categories",options.findByKindAndActiveTrueOrderByName("CATEGORY"));
        model.addAttribute("locations",options.findByKindAndActiveTrueOrderByName("LOCATION"));
    }
    private ModelAndView error(HttpStatus status,String message) {
        var view=new ModelAndView("error");view.setStatus(status);view.addObject("status",status.value());view.addObject("errorMessage",message);return view;
    }
    @ExceptionHandler(IllegalArgumentException.class) public ModelAndView invalid(IllegalArgumentException ex) { return error(HttpStatus.BAD_REQUEST,ex.getMessage()); }
    @ExceptionHandler(AccessDeniedException.class) public ModelAndView denied() { return error(HttpStatus.FORBIDDEN,"Anda tidak memiliki akses ke halaman atau tindakan ini."); }
    @ExceptionHandler(ResponseStatusException.class) public ModelAndView missing(ResponseStatusException ex) { return error(HttpStatus.valueOf(ex.getStatusCode().value()),"Data tidak ditemukan atau sudah tidak tersedia."); }
    @ExceptionHandler({DataIntegrityViolationException.class,ObjectOptimisticLockingFailureException.class})
    public ModelAndView conflict() { return error(HttpStatus.CONFLICT,"Data sudah berubah atau sudah digunakan. Muat ulang halaman dan coba kembali."); }
    @ExceptionHandler(MaxUploadSizeExceededException.class) public ModelAndView upload() { return error(HttpStatus.PAYLOAD_TOO_LARGE,"Foto terlalu besar. Maksimal 2 MB per foto dan tiga foto per laporan."); }
}
