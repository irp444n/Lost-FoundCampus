package com.lostfound.campus.service;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import java.awt.image.BufferedImage;
import java.awt.Color;
import java.io.*;
import java.util.*;

@Service
public class PhotoService {
    public List<byte[]> validate(List<MultipartFile> files) {
        if (files==null) return List.of();
        var actual=files.stream().filter(f -> !f.isEmpty()).toList();
        if (actual.size()>3) throw new IllegalArgumentException("Maksimal tiga foto per laporan.");
        List<byte[]> result=new ArrayList<>();
        for (var file:actual) result.add(sanitize(file));
        return result;
    }
    private byte[] sanitize(MultipartFile file) {
        if (file.getSize()>2*1024*1024) throw new IllegalArgumentException("Setiap foto maksimal 2 MB.");
        String name=Optional.ofNullable(file.getOriginalFilename()).orElse("").toLowerCase(Locale.ROOT);
        if (!(name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")))
            throw new IllegalArgumentException("Foto harus berupa JPG atau PNG.");
        try (var input=ImageIO.createImageInputStream(new ByteArrayInputStream(file.getBytes()))) {
            var readers=ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IllegalArgumentException("Isi berkas bukan gambar yang valid.");
            ImageReader reader=readers.next();
            try {
                String format=reader.getFormatName();
                if (!Set.of("JPEG","JPG","PNG").contains(format.toUpperCase(Locale.ROOT)))
                    throw new IllegalArgumentException("Format gambar tidak didukung.");
                reader.setInput(input, true, true);
                int width=reader.getWidth(0), height=reader.getHeight(0);
                if (width<1 || height<1 || width>4096 || height>4096 || (long)width*height>12_000_000)
                    throw new IllegalArgumentException("Foto maksimal 4096 piksel per sisi dan 12 megapiksel.");
                BufferedImage original=reader.read(0);
                double scale=Math.min(1.0,1600.0/Math.max(width,height));
                BufferedImage safe=new BufferedImage(Math.max(1,(int)(width*scale)),Math.max(1,(int)(height*scale)),BufferedImage.TYPE_INT_RGB);
                var graphics=safe.createGraphics();
                try { graphics.setColor(Color.WHITE); graphics.fillRect(0,0,safe.getWidth(),safe.getHeight()); graphics.drawImage(original,0,0,safe.getWidth(),safe.getHeight(),null); }
                finally { graphics.dispose(); }
                var output=new ByteArrayOutputStream();
                ImageIO.write(safe,"jpg",output);
                return output.toByteArray();
            } finally { reader.dispose(); }
        } catch (IOException ex) { throw new IllegalArgumentException("Foto tidak dapat dibaca. Pilih foto JPG atau PNG lain."); }
    }
}
