package qlvb.kyso;

import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

/**
 * Tự tìm vị trí đặt chữ ký trên tệp PDF theo nghiệp vụ ký:
 * ký nháy cạnh "./.", ký chính phía trên họ tên người ký, ký đóng dấu trùm 1/3 chữ ký chính về bên trái.
 * Lấy lần xuất hiện cuối cùng vì phần ký luôn nằm cuối văn bản.
 */
public class ViTriKyFinder {

    public static final float RONG_KY_CHINH = 190;
    public static final float CAO_KY_CHINH = 64;
    public static final float RONG_KY_NHAY = 96;
    public static final float CAO_KY_NHAY = 32;
    /** Con dấu tròn: đường kính (pt). */
    public static final float CO_DAU = 78;
    private static final float LE = 18;
    /** Khoảng trống tối thiểu giữa ô ký nháy và chữ của văn bản (pt, ~1,4 mm). */
    private static final float CACH_CHU = 4;

    public Optional<ViTriKy> timViTri(PDDocument doc, LoaiChuKy loai, String hoTenNguoiKy) throws IOException {
        return switch (loai) {
            case KY_NHAY -> timKyNhay(doc);
            case KY_CHINH -> timTuKhoa(doc, hoTenNguoiKy).map(this::khungKyChinh);
            case KY_DONG_DAU -> timTuKhoa(doc, hoTenNguoiKy).map(this::khungKyChinh).map(ViTriKyFinder::khungDongDau);
        };
    }

    /**
     * Khung con dấu: hình vuông chứa dấu tròn, đặt sao cho dấu trùm khoảng 1/3 chữ ký chính về phía bên trái
     * (Nghị định 30/2020/NĐ-CP), căn giữa theo chiều cao khung ký chính.
     */
    public static ViTriKy khungDongDau(ViTriKy kyChinh) {
        float x = kyChinh.x() + kyChinh.rong() / 3 - CO_DAU;
        float y = kyChinh.y() + kyChinh.cao() / 2 - CO_DAU / 2;
        return new ViTriKy(kyChinh.trang(), Math.max(LE, x), y, CO_DAU, CO_DAU);
    }

    /**
     * Ký nháy cạnh dấu "./." cuối nội dung. Khung ký nháy (96×32pt) cao hơn một dòng chữ nên dễ đè lên dòng trên/dưới
     * (vd "KT. GIÁM ĐỐC" ngay dưới khi "./." sát lề phải): thử lần lượt các vị trí bên phải "./." (ngang đỉnh, giữa,
     * ngang chân dòng) rồi bên dưới dòng, lấy vị trí đầu tiên không đè chữ nào; nếu chỗ nào cũng đè thì lấy chỗ đè ít nhất.
     */
    Optional<ViTriKy> timKyNhay(PDDocument doc) throws IOException {
        BoThuChu thu = new BoThuChu(doc);
        thu.getText(doc);
        Optional<ViTriChu> tim = timTrong(thu, "./.");
        if (tim.isEmpty()) {
            return Optional.empty();
        }
        ViTriChu chu = tim.get();
        List<float[]> oChu = new ArrayList<>();
        for (DongChu d : thu.dong) {
            if (d.trang == chu.trang() && !d.viTri.isEmpty() && !d.text.isBlank()) {
                oChu.add(khungCua(d));
            }
        }
        // dò các hàng: ngang đỉnh / giữa / chân dòng "./." và ngay dưới dòng; mỗi hàng dò ngang từng 6pt.
        // Chọn chỗ không đè chữ, gần "./." nhất (ưu tiên bên phải trên cùng dòng); không có thì chỗ đè ít nhất.
        float[] hang = {
            chu.yTren() + 2 - CAO_KY_NHAY,
            (chu.yDuoi() + chu.yTren()) / 2 - CAO_KY_NHAY / 2,
            chu.yDuoi() - 2,
            chu.yDuoi() - CAO_KY_NHAY - 4,
        };
        float giuaDong = (chu.yDuoi() + chu.yTren()) / 2;
        float xMax = chu.rongTrang() - LE - RONG_KY_NHAY;
        ViTriKy tot = null;
        float itNhat = Float.MAX_VALUE;
        float gan = Float.MAX_VALUE;
        for (float y : hang) {
            for (float x = LE; x <= xMax; x += 6) {
                ViTriKy k = new ViTriKy(chu.trang(), x, y, RONG_KY_NHAY, CAO_KY_NHAY);
                float de = 0;
                for (float[] o : oChu) {
                    de += giao(k, o);
                }
                float xa = Math.abs(x - (chu.xPhai() + 6)) + 1.5f * Math.abs(y + CAO_KY_NHAY / 2 - giuaDong);
                if (de < itNhat || (de == itNhat && xa < gan)) {
                    itNhat = de;
                    gan = xa;
                    tot = k;
                }
            }
        }
        return Optional.of(tot);
    }

    /** Khung bao một đoạn chữ: {trái, dưới, phải, trên} theo tọa độ PDF. */
    private static float[] khungCua(DongChu d) {
        float trai = Float.MAX_VALUE, phai = -Float.MAX_VALUE, duoi = Float.MAX_VALUE, tren = -Float.MAX_VALUE;
        for (TextPosition tp : d.viTri) {
            float y = d.chieuCaoTrang - tp.getYDirAdj();
            trai = Math.min(trai, tp.getXDirAdj());
            phai = Math.max(phai, tp.getXDirAdj() + tp.getWidthDirAdj());
            duoi = Math.min(duoi, y - 2);
            tren = Math.max(tren, y + tp.getHeightDir());
        }
        // nới mỗi phía CACH_CHU: ô ký không chỉ không đè mà còn cách chữ một khoảng, nhìn không bị dính vào chữ
        return new float[] { trai - CACH_CHU, duoi - CACH_CHU, phai + CACH_CHU, tren + CACH_CHU };
    }

    /** Diện tích phần khung ký đè lên khung chữ. */
    private static float giao(ViTriKy k, float[] o) {
        float r = Math.min(k.x() + k.rong(), o[2]) - Math.max(k.x(), o[0]);
        float c = Math.min(k.y() + k.cao(), o[3]) - Math.max(k.y(), o[1]);
        return r > 0 && c > 0 ? r * c : 0;
    }

    private ViTriKy khungKyChinh(ViTriChu chu) {
        float giua = (chu.xTrai() + chu.xPhai()) / 2;
        return trongTrang(new ViTriKy(chu.trang(), giua - RONG_KY_CHINH / 2, chu.yTren() + 4, RONG_KY_CHINH, CAO_KY_CHINH), chu.rongTrang());
    }

    /** Dịch khung vào trong trang, cách mép trái/phải ít nhất LE. */
    private static ViTriKy trongTrang(ViTriKy k, float rongTrang) {
        float x = Math.max(LE, Math.min(k.x(), rongTrang - LE - k.rong()));
        return new ViTriKy(k.trang(), x, k.y(), k.rong(), k.cao());
    }

    Optional<ViTriChu> timTuKhoa(PDDocument doc, String tuKhoa) throws IOException {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return Optional.empty();
        }
        BoThuChu thu = new BoThuChu(doc);
        thu.getText(doc);
        return timTrong(thu, tuKhoa);
    }

    private static Optional<ViTriChu> timTrong(BoThuChu thu, String tuKhoa) {
        String can = chuanHoa(tuKhoa);
        ViTriChu cuoi = null;
        for (DongChu dong : thu.dong) {
            String text = chuanHoa(dong.text);
            int i = text.lastIndexOf(can);
            if (i >= 0 && i + can.length() <= dong.viTri.size()) {
                TextPosition dau = dong.viTri.get(i);
                TextPosition cuoiChu = dong.viTri.get(i + can.length() - 1);
                float yDuoi = dong.chieuCaoTrang - dau.getYDirAdj();
                cuoi = new ViTriChu(
                    dong.trang,
                    dong.chieuRongTrang,
                    dau.getXDirAdj(),
                    cuoiChu.getXDirAdj() + cuoiChu.getWidthDirAdj(),
                    yDuoi,
                    yDuoi + dau.getHeightDir()
                );
            }
        }
        return Optional.ofNullable(cuoi);
    }

    /** Có tìm thấy họ tên người ký trên văn bản không (quyết định ký chính hay ký nháy). */
    public boolean coHoTen(PDDocument doc, String hoTen) throws IOException {
        return timTuKhoa(doc, hoTen).isPresent();
    }

    /**
     * Chỗ trống văn thư điền khi cấp số (trang đầu): sau "Số:" và sau "ngày", "tháng", "năm" trên dòng địa danh.
     * Trả về rỗng nếu văn bản không theo thể thức (ví dụ tệp người dùng tự tải lên).
     */
    public Optional<ChoDienSo> timChoDienSo(PDDocument doc) throws IOException {
        BoThuChu thu = new BoThuChu(doc);
        thu.setStartPage(1);
        thu.setEndPage(1);
        thu.getText(doc);
        ViTriChu so = null;
        ViTriChu ngay = null;
        ViTriChu thang = null;
        ViTriChu nam = null;
        for (DongChu dong : thu.dong) {
            String text = chuanHoa(dong.text);
            if (so == null) {
                so = viTriDauTien(dong, text, "Số:");
            }
            if (ngay == null && text.contains("tháng") && text.contains("năm")) {
                ngay = viTriDauTien(dong, text, "ngày");
                thang = viTriDauTien(dong, text, "tháng");
                nam = viTriDauTien(dong, text, "năm");
            }
        }
        if (so == null || ngay == null || thang == null || nam == null) {
            return Optional.empty();
        }
        return Optional.of(new ChoDienSo(so.xPhai(), so.yDuoi(), ngay.xPhai(), thang.xPhai(), nam.xPhai(), ngay.yDuoi()));
    }

    /** Tọa độ (pt) để điền: số ngay sau "Số:", ngày/tháng/năm ngay sau các chữ tương ứng. */
    public record ChoDienSo(float xSo, float ySo, float xNgay, float xThang, float xNam, float yNgay) {}

    private static ViTriChu viTriDauTien(DongChu dong, String text, String tuKhoa) {
        int i = text.indexOf(tuKhoa);
        if (i < 0 || i + tuKhoa.length() > dong.viTri.size()) {
            return null;
        }
        TextPosition dau = dong.viTri.get(i);
        TextPosition cuoi = dong.viTri.get(i + tuKhoa.length() - 1);
        float yDuoi = dong.chieuCaoTrang - dau.getYDirAdj();
        return new ViTriChu(dong.trang, dong.chieuRongTrang, dau.getXDirAdj(), cuoi.getXDirAdj() + cuoi.getWidthDirAdj(), yDuoi, yDuoi + dau.getHeightDir());
    }

    private static String chuanHoa(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFC);
    }

    public enum LoaiChuKy {
        KY_NHAY,
        KY_CHINH,
        KY_DONG_DAU,
    }

    /** Vị trí khung chữ ký: trang (đếm từ 0), góc dưới trái (x, y) theo hệ tọa độ PDF, kích thước. */
    public record ViTriKy(int trang, float x, float y, float rong, float cao) {}

    record ViTriChu(int trang, float rongTrang, float xTrai, float xPhai, float yDuoi, float yTren) {}

    private record DongChu(int trang, float chieuCaoTrang, float chieuRongTrang, String text, List<TextPosition> viTri) {}

    /** Ghi lại từng dòng chữ kèm tọa độ từng ký tự; mỗi ký tự ứng đúng một phần tử TextPosition. */
    private static class BoThuChu extends PDFTextStripper {

        private final PDDocument doc;
        private final List<DongChu> dong = new ArrayList<>();

        BoThuChu(PDDocument doc) {
            this.doc = doc;
            setSortByPosition(true);
        }

        @Override
        protected void writeString(String text, List<TextPosition> textPositions) {
            StringBuilder sb = new StringBuilder();
            List<TextPosition> viTri = new ArrayList<>();
            for (TextPosition tp : textPositions) {
                String u = Normalizer.normalize(tp.getUnicode(), Normalizer.Form.NFC);
                for (int k = 0; k < u.length(); k++) {
                    sb.append(u.charAt(k));
                    viTri.add(tp);
                }
            }
            int trang = getCurrentPageNo() - 1;
            var khoGiay = doc.getPage(trang).getMediaBox();
            dong.add(new DongChu(trang, khoGiay.getHeight(), khoGiay.getWidth(), sb.toString(), viTri));
        }
    }
}
