package qlvb.web.rest;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import qlvb.service.NghiepVuException;
import qlvb.service.QuanTriService;
import qlvb.service.dto.QuanTriDTO.*;

/** API màn quản trị (chỉ ROLE_ADMIN – chặn ở SecurityConfiguration). */
@RestController
@RequestMapping("/api/quan-tri")
public class QuanTriResource {

    private final QuanTriService service;

    public QuanTriResource(QuanTriService service) {
        this.service = service;
    }

    @ExceptionHandler(NghiepVuException.class)
    public ProblemDetail loiNghiepVu(NghiepVuException e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        pd.setTitle("Không thực hiện được");
        return pd;
    }

    @GetMapping("/tong-quan")
    public TongQuan tongQuan() {
        return service.tongQuan();
    }

    @GetMapping("/can-bo")
    public List<CanBoQuanTri> canBo() {
        return service.canBo();
    }

    @PostMapping("/can-bo")
    public CanBoQuanTri taoCanBo(@RequestBody LuuCanBo yeuCau) {
        return service.taoCanBo(yeuCau);
    }

    @PutMapping("/can-bo/{id}")
    public CanBoQuanTri suaCanBo(@PathVariable Long id, @RequestBody LuuCanBo yeuCau) {
        return service.suaCanBo(id, yeuCau);
    }

    @PutMapping("/can-bo/{id}/mat-khau")
    public void datMatKhau(@PathVariable Long id, @RequestBody DatMatKhau yeuCau) {
        service.datMatKhau(id, yeuCau.matKhau());
    }

    @GetMapping("/chung-thu")
    public List<ChungThuQuanTri> chungThu() {
        return service.chungThu();
    }

    @PostMapping("/chung-thu")
    public ChungThuQuanTri capChungThu(@RequestBody CapChungThu yeuCau) {
        return service.capChungThu(yeuCau);
    }

    /** Đăng ký chứng thư VNPT SmartCA cho cán bộ từ tệp PDF cán bộ đó đã ký bằng SmartCA. */
    @PostMapping(value = "/chung-thu/ngoai", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ChungThuQuanTri dangKyChungThuNgoai(
        @RequestParam("nguoiDungId") Long nguoiDungId,
        @RequestParam("tep") org.springframework.web.multipart.MultipartFile tep
    ) throws java.io.IOException {
        return service.dangKyChungThuNgoai(nguoiDungId, tep.getBytes());
    }

    @PutMapping("/chung-thu/{id}/trang-thai")
    public ChungThuQuanTri doiTrangThai(@PathVariable Long id, @RequestBody DoiTrangThai yeuCau) {
        return service.doiTrangThai(id, yeuCau.trangThai());
    }
}
