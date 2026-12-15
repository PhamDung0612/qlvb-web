package qlvb.web.rest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import qlvb.domain.enumeration.HuongVanBan;
import qlvb.service.NghiepVuException;
import qlvb.service.QuyTrinhVanBanService;
import qlvb.service.QuyTrinhVanBanService.NoiDungTep;
import qlvb.service.dto.QuyTrinhDTO.*;

/** API cho các màn hình quy trình: văn bản đi, ký số, kiểm tra chữ ký, văn bản đến liên thông. */
@RestController
@RequestMapping("/api/quy-trinh")
public class QuyTrinhResource {

    private final QuyTrinhVanBanService service;

    public QuyTrinhResource(QuyTrinhVanBanService service) {
        this.service = service;
    }

    @ExceptionHandler(NghiepVuException.class)
    public ProblemDetail loiNghiepVu(NghiepVuException e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        pd.setTitle("Không thực hiện được");
        return pd;
    }

    // ---- Người dùng, danh mục ----

    @GetMapping("/toi")
    public CanBo toi() {
        return service.thongTinToi();
    }

    @GetMapping("/thong-ke")
    public ThongKe thongKe() {
        return service.thongKe();
    }

    @GetMapping("/nguoi-ky")
    public List<CanBo> nguoiKyKhaDung() {
        return service.nguoiKyKhaDung();
    }

    @GetMapping("/van-thu")
    public List<CanBo> vanThuCoQuan() {
        return service.vanThuCoQuan();
    }

    @GetMapping("/so-van-ban")
    public List<LuaChon> soVanBan(@RequestParam HuongVanBan loai) {
        return service.soVanBan(loai);
    }

    @GetMapping("/co-quan-nhan")
    public List<LuaChon> coQuanNhan() {
        return service.coQuanNhan();
    }

    // ---- Văn bản đi ----

    @GetMapping("/van-ban-di")
    public List<VanBanTomTat> danhSachVanBanDi(@RequestParam(defaultValue = "cho-xu-ly") String loai) {
        return service.danhSachVanBanDi(loai);
    }

    @GetMapping("/can-cho-y-kien")
    public List<VanBanTomTat> canChoYKien() {
        return service.canChoYKien();
    }

    @GetMapping("/xem-de-biet")
    public List<XemDeBiet> xemDeBiet() {
        return service.xemDeBiet();
    }

    @GetMapping("/tim-kiem")
    public List<VanBanTomTat> timKiem(@RequestParam(required = false) String q) {
        return service.timKiem(q);
    }

    @GetMapping("/van-ban/{id}")
    public ChiTietVanBan chiTiet(@PathVariable Long id) {
        return service.chiTiet(id);
    }

    @PostMapping("/van-ban-di")
    public Map<String, Long> soan(@RequestBody SoanVanBan yeuCau) {
        return Map.of("id", service.soan(yeuCau));
    }

    @PutMapping("/van-ban/{id}/trich-yeu")
    public void suaTrichYeu(@PathVariable Long id, @RequestBody SoanVanBan yeuCau) {
        service.suaTrichYeu(id, yeuCau);
    }

    @PostMapping(value = "/van-ban/{id}/tep", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Long> taiLenTep(@PathVariable Long id, @RequestParam("tep") MultipartFile tep) throws IOException {
        if (tep.isEmpty()) {
            throw new NghiepVuException("Tệp rỗng");
        }
        return Map.of("id", service.taiLenTep(id, tep.getOriginalFilename(), tep.getBytes()));
    }

    @PostMapping("/van-ban/{id}/tep-mau")
    public Map<String, Long> sinhTepMau(@PathVariable Long id, @RequestParam Long nguoiKyChinhId) {
        return Map.of("id", service.sinhTepMau(id, nguoiKyChinhId));
    }

    @DeleteMapping("/tep/{tepId}")
    public void xoaTep(@PathVariable Long tepId) {
        service.xoaTep(tepId);
    }

    @PostMapping("/van-ban/{id}/trinh")
    public void trinh(@PathVariable Long id, @RequestBody ChuyenXuLy yeuCau) {
        service.trinh(id, yeuCau);
    }

    @PostMapping("/van-ban/{id}/chuyen-van-thu")
    public void chuyenVanThu(@PathVariable Long id, @RequestBody(required = false) ChuyenXuLy yeuCau) {
        service.chuyenVanThu(id, yeuCau);
    }

    @PostMapping("/van-ban/{id}/tra-lai")
    public void traLai(@PathVariable Long id, @RequestBody TraLai yeuCau) {
        service.traLai(id, yeuCau.lyDo());
    }

    @PostMapping("/tep/{tepId}/khoi-phuc/{phienBan}")
    public void khoiPhuc(@PathVariable Long tepId, @PathVariable int phienBan) {
        service.khoiPhuc(tepId, phienBan);
    }

    @PostMapping("/van-ban/{id}/cho-y-kien")
    public void choYKien(@PathVariable Long id, @RequestBody YKien yeuCau) {
        service.choYKien(id, yeuCau.yKien());
    }

    @GetMapping("/can-bo")
    public List<CanBo> canBoCoQuan() {
        return service.canBoCoQuan();
    }

    @PostMapping("/van-ban/{id}/xu-ly-lai")
    public void xuLyLai(@PathVariable Long id, @RequestBody YKien yeuCau) {
        service.xuLyLai(id, yeuCau.yKien());
    }

    @PostMapping("/van-ban/{id}/lay-lai")
    public void layLai(@PathVariable Long id, @RequestBody(required = false) YKien yeuCau) {
        service.layLai(id, yeuCau != null ? yeuCau.yKien() : null);
    }

    @PutMapping("/van-ban/{id}/du-kien-nhan")
    public void datDuKienNhan(@PathVariable Long id, @RequestBody List<Long> donViIds) {
        service.datDuKienNhan(id, donViIds);
    }

    @PostMapping("/tep/{tepId}/dong-dau-den")
    public LichSu dongDauDen(@PathVariable Long tepId, @RequestBody(required = false) YeuCauDongDau yeuCau) {
        return service.dongDauDen(tepId, yeuCau);
    }

    @PostMapping("/van-ban/{id}/chuyen-xu-ly-den")
    public void chuyenXuLyDen(@PathVariable Long id, @RequestBody ChuyenXuLy yeuCau) {
        service.chuyenXuLyDen(id, yeuCau);
    }

    @PostMapping("/van-ban/{id}/ket-thuc")
    public void ketThuc(@PathVariable Long id, @RequestBody(required = false) YKien yeuCau) {
        service.ketThuc(id, yeuCau != null ? yeuCau.yKien() : null);
    }

    @PostMapping("/van-ban/{id}/cap-so")
    public void capSo(@PathVariable Long id, @RequestBody CapSo yeuCau) {
        service.capSo(id, yeuCau);
    }

    @PostMapping("/tep/{tepId}/dong-dau")
    public LichSu dongDau(@PathVariable Long tepId, @RequestBody(required = false) YeuCauDongDau yeuCau) {
        return service.dongDau(tepId, yeuCau);
    }

    @PostMapping("/van-ban/{id}/phat-hanh")
    public void phatHanh(@PathVariable Long id, @RequestBody PhatHanh yeuCau) {
        service.phatHanh(id, yeuCau);
    }

    // ---- Ký số ----

    @GetMapping("/cho-toi-ky")
    public List<ChoKy> choToiKy() {
        return service.choToiKy();
    }

    @PostMapping("/tep/{tepId}/ky")
    public LichSu ky(@PathVariable Long tepId, @RequestBody(required = false) YeuCauKy yeuCau) {
        return service.ky(tepId, yeuCau);
    }

    @GetMapping("/tep/{tepId}/vi-tri-ky")
    public ViTriKyDTO viTriKy(@PathVariable Long tepId, @RequestParam(required = false) Boolean kyNhay) {
        return service.viTriKyDuKien(tepId, kyNhay);
    }

    @GetMapping(value = "/tep/{tepId}/trang/{trang}", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] anhTrang(@PathVariable Long tepId, @PathVariable int trang) {
        return service.anhTrang(tepId, trang);
    }

    @GetMapping("/tep/{tepId}/noi-dung")
    public ResponseEntity<byte[]> noiDung(
        @PathVariable Long tepId,
        @RequestParam(required = false) Integer phienBan,
        @RequestParam(defaultValue = "false") boolean taiVe
    ) {
        NoiDungTep tep = service.noiDungTep(tepId, phienBan);
        ContentDisposition cd = (taiVe ? ContentDisposition.attachment() : ContentDisposition.inline())
            .filename(tep.tenTep(), StandardCharsets.UTF_8)
            .build();
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, cd.toString())
            .body(tep.noiDung());
    }

    @GetMapping("/tep/{tepId}/chu-ky")
    public KetQuaKiemTraTep chuKyCuaTep(@PathVariable Long tepId) {
        return service.kiemTraTep(tepId);
    }

    /** Ký ngoài hệ thống bằng VNPT SmartCA – bước 1: khóa tệp, ghi mã băm bản giao ra (tải tệp bằng /tep/{id}/noi-dung). */
    @PostMapping("/tep/{tepId}/ky-ngoai")
    public KyNgoai batDauKyNgoai(@PathVariable Long tepId) {
        return service.batDauKyNgoai(tepId);
    }

    /** Bước 3: tải lên tệp đã ký bằng ứng dụng SmartCA. */
    @PostMapping(value = "/ky-ngoai/{id}/tai-len", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public LichSu taiLenKyNgoai(@PathVariable Long id, @RequestParam("tep") MultipartFile tep) throws IOException {
        return service.taiLenKyNgoai(id, tep.getBytes(), tep.getOriginalFilename());
    }

    @PostMapping("/ky-ngoai/{id}/huy")
    public void huyKyNgoai(@PathVariable Long id) {
        service.huyKyNgoai(id);
    }

    @PostMapping(value = "/kiem-tra-chu-ky", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public KetQuaKiemTraTep kiemTraChuKy(@RequestParam("tep") MultipartFile tep) throws IOException {
        return service.kiemTra(tep.getBytes(), tep.getOriginalFilename());
    }

    @GetMapping("/lich-su-ky")
    public List<LichSu> lichSuKy(@RequestParam(defaultValue = "true") boolean cuaToi) {
        return service.lichSuKy(cuaToi);
    }

    // ---- Văn bản đến ----

    @GetMapping("/van-ban-den")
    public List<VanBanDen> danhSachVanBanDen(@RequestParam(defaultValue = "cho-tiep-nhan") String loai) {
        return service.danhSachVanBanDen(loai);
    }

    @PostMapping("/van-ban-den/{donViNhanId}/vao-so")
    public VanBanDen vaoSo(@PathVariable Long donViNhanId, @RequestBody VaoSo yeuCau) {
        return service.vaoSo(donViNhanId, yeuCau);
    }

    @PostMapping("/van-ban/{id}/ra-soat-the-thuc")
    public void raSoatTheThuc(@PathVariable Long id, @RequestBody RaSoatTheThuc yeuCau) {
        service.raSoatTheThuc(id, yeuCau);
    }

    @PostMapping("/van-ban-den/{donViNhanId}/tiep-nhan")
    public VanBanDen tiepNhan(@PathVariable Long donViNhanId, @RequestBody TiepNhan yeuCau) {
        return service.tiepNhan(donViNhanId, yeuCau);
    }

    @PostMapping("/van-ban-den/{donViNhanId}/tu-choi")
    public VanBanDen tuChoi(@PathVariable Long donViNhanId, @RequestBody TuChoi yeuCau) {
        return service.tuChoi(donViNhanId, yeuCau.lyDo());
    }
}
