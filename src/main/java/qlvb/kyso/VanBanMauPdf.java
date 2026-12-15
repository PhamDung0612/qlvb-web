package qlvb.kyso;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

/**
 * Sinh tệp PDF dự thảo theo bố cục văn bản hành chính (Nghị định 30/2020): quốc hiệu, tên cơ quan,
 * số ký hiệu để trống, trích yếu, nội dung kết thúc bằng "./.", nơi nhận và khối chữ ký có họ tên người ký.
 * Dùng cho dữ liệu mẫu và nút "Sinh dự thảo mẫu" để demo không phụ thuộc tệp người dùng tải lên.
 */
public class VanBanMauPdf {

    private static final float LE_TRAI = 70;
    private static final float LE_PHAI = 60;
    private static final float CO_CHU = 12.5f;
    private static final float DONG = 18;

    private final File tepFont;
    private final File tepFontDam;

    public VanBanMauPdf(File tepFont) {
        this.tepFont = tepFont;
        File dam = new File(tepFont.getParentFile(), tepFont.getName().replace(".ttf", "bd.ttf"));
        this.tepFontDam = dam.isFile() ? dam : tepFont;
    }

    public record NoiDung(
        String coQuanChuQuan,
        String coQuan,
        String kyHieu,
        String diaDanh,
        String tenLoai,
        String trichYeu,
        List<String> doan,
        List<String> noiNhan,
        List<String> chucDanhKy,
        String hoTenKy
    ) {}

    public byte[] tao(NoiDung nd) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDFont thuong = PDType0Font.load(doc, tepFont);
            PDFont dam = PDType0Font.load(doc, tepFontDam);
            PDRectangle a4 = PDRectangle.A4;
            float rongNoiDung = a4.getWidth() - LE_TRAI - LE_PHAI;
            float tamTrai = 160;
            float tamPhai = 410;

            PDPage trang = new PDPage(a4);
            doc.addPage(trang);
            PDPageContentStream cs = new PDPageContentStream(doc, trang);
            float y = a4.getHeight() - 60;

            giua(cs, thuong, 11, tamTrai, y, nd.coQuanChuQuan().toUpperCase());
            giua(cs, dam, 11, tamPhai, y, "CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM");
            y -= 15;
            giua(cs, dam, 11, tamTrai, y, nd.coQuan().toUpperCase());
            giua(cs, dam, 12, tamPhai, y, "Độc lập - Tự do - Hạnh phúc");
            y -= 30;
            giua(cs, thuong, 12, tamTrai, y, "Số:        /" + nd.kyHieu());
            giua(cs, thuong, 12, tamPhai, y, nd.diaDanh() + ", ngày         tháng         năm           ");
            y -= 40;

            giua(cs, dam, 14, a4.getWidth() / 2, y, nd.tenLoai().toUpperCase());
            y -= 18;
            for (String d : ngatDong(dam, 13, nd.trichYeu(), 380)) {
                giua(cs, dam, 13, a4.getWidth() / 2, y, d);
                y -= 17;
            }
            y -= 18;

            for (int i = 0; i < nd.doan().size(); i++) {
                String doan = nd.doan().get(i) + (i == nd.doan().size() - 1 ? "./." : "");
                List<String> dong = ngatDong(thuong, CO_CHU, doan, rongNoiDung - 28);
                for (int j = 0; j < dong.size(); j++) {
                    if (y < 90) {
                        cs.close();
                        trang = new PDPage(a4);
                        doc.addPage(trang);
                        cs = new PDPageContentStream(doc, trang);
                        y = a4.getHeight() - 70;
                    }
                    viet(cs, thuong, CO_CHU, LE_TRAI + (j == 0 ? 28 : 0), y, dong.get(j));
                    y -= DONG;
                }
            }

            // Khối nơi nhận và chữ ký cần khoảng 190pt; không đủ thì sang trang mới
            if (y < 230) {
                cs.close();
                trang = new PDPage(a4);
                doc.addPage(trang);
                cs = new PDPageContentStream(doc, trang);
                y = a4.getHeight() - 70;
            }
            y -= 16;
            float yKhoi = y;
            viet(cs, dam, 11, LE_TRAI, y, "Nơi nhận:");
            y -= 14;
            for (String n : nd.noiNhan()) {
                viet(cs, thuong, 10, LE_TRAI, y, "- " + n);
                y -= 13;
            }

            y = yKhoi;
            for (String c : nd.chucDanhKy()) {
                giua(cs, dam, 12, tamPhai, y, c.toUpperCase());
                y -= 16;
            }
            y -= 74;
            giua(cs, dam, 12, tamPhai, y, nd.hoTenKy());
            cs.close();

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        }
    }

    private static List<String> ngatDong(PDFont font, float co, String text, float rong) throws IOException {
        List<String> ketQua = new ArrayList<>();
        StringBuilder dong = new StringBuilder();
        for (String tu : text.split(" ")) {
            String thu = dong.isEmpty() ? tu : dong + " " + tu;
            if (doRong(font, co, thu) > rong && !dong.isEmpty()) {
                ketQua.add(dong.toString());
                dong = new StringBuilder(tu);
            } else {
                dong = new StringBuilder(thu);
            }
        }
        if (!dong.isEmpty()) {
            ketQua.add(dong.toString());
        }
        return ketQua;
    }

    private static float doRong(PDFont font, float co, String text) throws IOException {
        return font.getStringWidth(text) / 1000 * co;
    }

    private static void giua(PDPageContentStream cs, PDFont font, float co, float tam, float y, String text) throws IOException {
        viet(cs, font, co, tam - doRong(font, co, text) / 2, y, text);
    }

    private static void viet(PDPageContentStream cs, PDFont font, float co, float x, float y, String text) throws IOException {
        cs.beginText();
        cs.setFont(font, co);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }
}
