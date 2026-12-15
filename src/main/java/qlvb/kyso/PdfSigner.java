package qlvb.kyso;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.Normalizer;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.common.PDStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAppearanceDictionary;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAppearanceStream;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.SignatureOptions;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDSignatureField;
import org.apache.pdfbox.util.Matrix;
import qlvb.kyso.ViTriKyFinder.ViTriKy;

/**
 * Nhúng chữ ký số vào tệp PDF: thêm ô chữ ký có hình hiển thị tại vị trí cho trước,
 * để PDFBox tính phần dữ liệu cần ký (ByteRange), gọi {@link KySoProvider} tạo khối CMS
 * rồi lưu theo kiểu nối thêm (incremental) để các chữ ký trước vẫn hợp lệ.
 */
public class PdfSigner {

    private static final DateTimeFormatter DINH_DANG_GIO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /** Font có đủ dấu tiếng Việt cho hình chữ ký; không có thì dùng Helvetica và bỏ dấu. */
    private final File tepFont;

    public PdfSigner(File tepFont) {
        this.tepFont = tepFont;
    }

    /** CHU_KY: khung chữ nhật có các dòng thông tin; CON_DAU: dấu tròn đỏ của cơ quan (văn thư ký đóng dấu). */
    public enum KieuHienThi {
        CHU_KY,
        CON_DAU,
    }

    /**
     * Nội dung hình chữ ký. Với con dấu: hoTen = tên cơ quan (chạy quanh vành dấu), chucVu = số ký hiệu,
     * donVi = ngày ban hành (hai dòng giữa dấu).
     */
    public record ThongTinHienThi(String hoTen, String chucVu, String donVi, String lyDo, KieuHienThi kieu) {
        public ThongTinHienThi(String hoTen, String chucVu, String donVi, String lyDo) {
            this(hoTen, chucVu, donVi, lyDo, KieuHienThi.CHU_KY);
        }
    }

    /** Chữ cần điền lên trang trước khi ký (văn thư điền số, ngày ban hành vào chỗ trống). Tọa độ pt, gốc dưới trái. */
    public record ChuDien(int trang, float x, float y, float coChu, String text) {}

    public byte[] ky(byte[] pdf, ViTriKy viTri, ThongTinHienThi hienThi, KySoProvider provider, ZonedDateTime thoiDiem)
        throws IOException {
        return ky(pdf, viTri, hienThi, provider, thoiDiem, List.of());
    }

    /**
     * Ký, đồng thời điền thêm chữ lên trang trong cùng lần lưu nối thêm: chữ ký mới phủ cả phần vừa điền,
     * các chữ ký trước vẫn hợp lệ với phần dữ liệu mà chúng đã ký.
     */
    public byte[] ky(byte[] pdf, ViTriKy viTri, ThongTinHienThi hienThi, KySoProvider provider, ZonedDateTime thoiDiem, List<ChuDien> dien)
        throws IOException {
        try (PDDocument doc = Loader.loadPDF(pdf); SignatureOptions tuyChon = new SignatureOptions()) {
            if (!dien.isEmpty()) {
                dienChu(doc, dien);
            }
            PDSignature chuKy = new PDSignature();
            chuKy.setFilter(PDSignature.FILTER_ADOBE_PPKLITE);
            chuKy.setSubFilter(PDSignature.SUBFILTER_ETSI_CADES_DETACHED);
            chuKy.setName(hienThi.hoTen());
            chuKy.setReason(hienThi.lyDo());
            chuKy.setLocation(hienThi.donVi());
            chuKy.setSignDate(GregorianCalendar.from(thoiDiem));

            tuyChon.setVisualSignature(new ByteArrayInputStream(taoHinhChuKy(doc, viTri, hienThi, thoiDiem)));
            tuyChon.setPage(viTri.trang());
            tuyChon.setPreferredSignatureSize(SignatureOptions.DEFAULT_SIGNATURE_SIZE * 2);

            doc.addSignature(chuKy, provider::taoChuKyCms, tuyChon);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.saveIncremental(out);
            return out.toByteArray();
        }
    }

    /** Dựng một tài liệu mẫu một trang chứa ô chữ ký và hình hiển thị; PDFBox ghép nó vào tệp khi ký. */
    private byte[] taoHinhChuKy(PDDocument goc, ViTriKy viTri, ThongTinHienThi hienThi, ZonedDateTime thoiDiem)
        throws IOException {
        PDRectangle khung = new PDRectangle(viTri.x(), viTri.y(), viTri.rong(), viTri.cao());
        try (PDDocument mau = new PDDocument()) {
            PDPage trang = new PDPage(goc.getPage(viTri.trang()).getMediaBox());
            mau.addPage(trang);
            PDAcroForm acroForm = new PDAcroForm(mau);
            mau.getDocumentCatalog().setAcroForm(acroForm);
            PDSignatureField oChuKy = new PDSignatureField(acroForm);
            PDAnnotationWidget widget = oChuKy.getWidgets().get(0);
            acroForm.setSignaturesExist(true);
            acroForm.setAppendOnly(true);
            acroForm.getCOSObject().setDirect(true);
            acroForm.getFields().add(oChuKy);
            widget.setRectangle(khung);

            PDFormXObject form = new PDFormXObject(new PDStream(mau));
            form.setResources(new PDResources());
            form.setFormType(1);
            form.setBBox(new PDRectangle(khung.getWidth(), khung.getHeight()));
            PDAppearanceDictionary appearance = new PDAppearanceDictionary();
            appearance.getCOSObject().setDirect(true);
            PDAppearanceStream appearanceStream = new PDAppearanceStream(form.getCOSObject());
            appearance.setNormalAppearance(appearanceStream);
            widget.setAppearance(appearance);

            PDFont font = taiFont(mau);
            try (PDPageContentStream cs = new PDPageContentStream(mau, appearanceStream)) {
                if (hienThi.kieu() == KieuHienThi.CON_DAU) {
                    veConDau(cs, font, khung.getWidth(), hienThi);
                } else {
                    veKhungChuKy(cs, font, khung, hienThi, thoiDiem);
                }
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            mau.save(out);
            return out.toByteArray();
        }
    }

    /**
     * Dấu "ĐẾN" của văn thư nơi nhận: khung chữ nhật đỏ ghi số đến, ngày đến, đặt tại vị trí chọn. Đây không phải
     * ký số mà là lưu nối thêm, nên các chữ ký số đã có trên tệp vẫn kiểm tra được với phần dữ liệu chúng đã ký.
     */
    public byte[] dongDauDen(byte[] pdf, ViTriKy viTri, String coQuan, int soDen, String ngayDen) throws IOException {
        try (PDDocument doc = Loader.loadPDF(pdf)) {
            PDPage trang = doc.getPage(viTri.trang());
            PDFont font = taiFont(doc);
            boolean coDau = font instanceof PDType0Font;
            float x = viTri.x();
            float y = viTri.y();
            float r = viTri.rong();
            float c = viTri.cao();
            try (PDPageContentStream cs = new PDPageContentStream(doc, trang, PDPageContentStream.AppendMode.APPEND, true, true)) {
                cs.setStrokingColor(0.84f, 0.11f, 0.11f);
                cs.setNonStrokingColor(0.84f, 0.11f, 0.11f);
                cs.setLineWidth(1.4f);
                cs.addRect(x, y, r, c);
                cs.stroke();
                String[] dong = { coQuan.toUpperCase(), "ĐẾN  Số: " + soDen, "Ngày: " + ngayDen, "Chuyển: ......................" };
                float[] co = { 6f, 9f, 7f, 6.5f };
                float yDong = y + c - 8;
                for (int i = 0; i < dong.length; i++) {
                    String d = coDau ? dong[i] : boDau(dong[i]);
                    float w = font.getStringWidth(d) / 1000 * co[i];
                    float coThat = w > r - 6 ? co[i] * (r - 6) / w : co[i];
                    cs.beginText();
                    cs.setFont(font, coThat);
                    cs.newLineAtOffset(x + 4, yDong);
                    cs.showText(d);
                    cs.endText();
                    yDong -= co[i] + 3;
                }
            }
            danhDauDaDoi(doc, trang);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.saveIncremental(out);
            return out.toByteArray();
        }
    }

    /** Lưu nối thêm chỉ ghi các đối tượng được đánh dấu đã đổi: trang, tài nguyên, bảng font, cây trang. */
    private static void danhDauDaDoi(PDDocument doc, PDPage trang) {
        trang.getCOSObject().setNeedToBeUpdated(true);
        PDResources tn = trang.getResources();
        if (tn != null) {
            tn.getCOSObject().setNeedToBeUpdated(true);
            org.apache.pdfbox.cos.COSBase fonts = tn.getCOSObject().getDictionaryObject(org.apache.pdfbox.cos.COSName.FONT);
            if (fonts instanceof org.apache.pdfbox.cos.COSDictionary d) {
                d.setNeedToBeUpdated(true);
            }
        }
        doc.getPages().getCOSObject().setNeedToBeUpdated(true);
        doc.getDocumentCatalog().getCOSObject().setNeedToBeUpdated(true);
    }

    private void dienChu(PDDocument doc, List<ChuDien> dien) throws IOException {
        PDFont font = taiFont(doc);
        boolean coDau = font instanceof PDType0Font;
        for (ChuDien c : dien) {
            PDPage trang = doc.getPage(c.trang());
            try (PDPageContentStream cs = new PDPageContentStream(doc, trang, PDPageContentStream.AppendMode.APPEND, true, true)) {
                cs.beginText();
                cs.setFont(font, c.coChu());
                cs.setNonStrokingColor(0f, 0f, 0f);
                cs.newLineAtOffset(c.x(), c.y());
                cs.showText(coDau ? c.text() : boDau(c.text()));
                cs.endText();
            }
            // lưu nối thêm chỉ ghi các đối tượng được đánh dấu đã đổi
            trang.getCOSObject().setNeedToBeUpdated(true);
            PDResources tn = trang.getResources();
            if (tn != null) {
                tn.getCOSObject().setNeedToBeUpdated(true);
                org.apache.pdfbox.cos.COSBase fonts = tn.getCOSObject().getDictionaryObject(org.apache.pdfbox.cos.COSName.FONT);
                if (fonts instanceof org.apache.pdfbox.cos.COSDictionary d) {
                    d.setNeedToBeUpdated(true);
                }
            }
        }
        doc.getPages().getCOSObject().setNeedToBeUpdated(true);
    }

    private void veKhungChuKy(PDPageContentStream cs, PDFont font, PDRectangle khung, ThongTinHienThi hienThi, ZonedDateTime thoiDiem)
        throws IOException {
        boolean coDau = font instanceof PDType0Font;
        List<String> dong = new ArrayList<>();
        dong.add("Ký bởi: " + hienThi.hoTen());
        if (hienThi.chucVu() != null) {
            dong.add(hienThi.chucVu());
        }
        if (hienThi.donVi() != null) {
            dong.add(hienThi.donVi());
        }
        dong.add("Thời gian: " + thoiDiem.format(DINH_DANG_GIO));

        float coChu = khung.getHeight() < 40 ? 6.5f : 8f;
        cs.setStrokingColor(0.11f, 0.36f, 0.65f);
        cs.setLineWidth(0.8f);
        cs.addRect(0.5f, 0.5f, khung.getWidth() - 1, khung.getHeight() - 1);
        cs.stroke();
        cs.beginText();
        cs.setNonStrokingColor(0.07f, 0.25f, 0.46f);
        cs.setFont(font, coChu);
        cs.setLeading(coChu * 1.25f);
        cs.newLineAtOffset(4, khung.getHeight() - coChu - 3);
        for (String d : dong) {
            cs.showText(coDau ? d : boDau(d));
            cs.newLine();
        }
        cs.endText();
    }

    /** Dấu tròn màu đỏ: hai vành tròn, tên cơ quan chạy quanh vành, giữa dấu là "ĐÃ KÝ SỐ", số ký hiệu và ngày. */
    private void veConDau(PDPageContentStream cs, PDFont font, float coKhung, ThongTinHienThi hienThi) throws IOException {
        boolean coDau = font instanceof PDType0Font;
        float tam = coKhung / 2;
        float r = tam - 1.5f;
        cs.setStrokingColor(0.84f, 0.11f, 0.11f);
        cs.setNonStrokingColor(0.84f, 0.11f, 0.11f);
        cs.setLineWidth(1.6f);
        veHinhTron(cs, tam, tam, r);
        cs.stroke();
        cs.setLineWidth(0.7f);
        veHinhTron(cs, tam, tam, r - 11);
        cs.stroke();

        // tên cơ quan chạy theo vành, căn giữa phía trên
        String ten = (coDau ? hienThi.hoTen() : boDau(hienThi.hoTen())).toUpperCase();
        float banKinhChu = r - 7.5f;
        float co = 6f;
        float tongRong = font.getStringWidth(ten) / 1000 * co;
        float gioiHan = (float) (1.75 * Math.PI * banKinhChu);
        if (tongRong > gioiHan) {
            co = co * gioiHan / tongRong;
            tongRong = gioiHan;
        }
        double goc = Math.PI / 2 + tongRong / banKinhChu / 2;
        for (int i = 0; i < ten.length(); ) {
            int cp = ten.codePointAt(i);
            String kyTu = new String(Character.toChars(cp));
            i += Character.charCount(cp);
            float w = font.getStringWidth(kyTu) / 1000 * co;
            double giua = goc - w / 2 / banKinhChu;
            float px = (float) (tam + banKinhChu * Math.cos(giua));
            float py = (float) (tam + banKinhChu * Math.sin(giua));
            cs.beginText();
            cs.setFont(font, co);
            cs.setTextMatrix(Matrix.getRotateInstance(giua - Math.PI / 2, px, py));
            cs.newLineAtOffset(-w / 2, -co * 0.35f);
            cs.showText(kyTu);
            cs.endText();
            goc -= w / banKinhChu;
        }

        String[] giuaDau = { coDau ? "ĐÃ KÝ SỐ" : "DA KY SO", hienThi.chucVu(), hienThi.donVi() };
        float[] coDong = { 7.5f, 6.5f, 5.5f };
        float y = tam + 7;
        for (int i = 0; i < giuaDau.length; i++) {
            if (giuaDau[i] == null) {
                continue;
            }
            String d = coDau ? giuaDau[i] : boDau(giuaDau[i]);
            float w = font.getStringWidth(d) / 1000 * coDong[i];
            cs.beginText();
            cs.setFont(font, coDong[i]);
            cs.newLineAtOffset(tam - w / 2, y);
            cs.showText(d);
            cs.endText();
            y -= coDong[i] + 3;
        }
    }

    /** Hình tròn xấp xỉ bằng 4 đường cong Bézier bậc ba. */
    private static void veHinhTron(PDPageContentStream cs, float cx, float cy, float r) throws IOException {
        float k = 0.5523f * r;
        cs.moveTo(cx + r, cy);
        cs.curveTo(cx + r, cy + k, cx + k, cy + r, cx, cy + r);
        cs.curveTo(cx - k, cy + r, cx - r, cy + k, cx - r, cy);
        cs.curveTo(cx - r, cy - k, cx - k, cy - r, cx, cy - r);
        cs.curveTo(cx + k, cy - r, cx + r, cy - k, cx + r, cy);
    }

    private PDFont taiFont(PDDocument doc) throws IOException {
        if (tepFont != null && tepFont.isFile()) {
            return PDType0Font.load(doc, tepFont);
        }
        return new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    }

    private static String boDau(String s) {
        String khongDau = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return khongDau.replace('đ', 'd').replace('Đ', 'D');
    }
}
