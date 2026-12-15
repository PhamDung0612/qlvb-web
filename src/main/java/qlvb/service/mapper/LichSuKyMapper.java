package qlvb.service.mapper;

import org.mapstruct.*;
import qlvb.domain.ChungThuSo;
import qlvb.domain.LichSuKy;
import qlvb.domain.NguoiDung;
import qlvb.domain.TepVanBan;
import qlvb.service.dto.ChungThuSoDTO;
import qlvb.service.dto.LichSuKyDTO;
import qlvb.service.dto.NguoiDungDTO;
import qlvb.service.dto.TepVanBanDTO;

/**
 * Mapper for the entity {@link LichSuKy} and its DTO {@link LichSuKyDTO}.
 */
@Mapper(componentModel = "spring")
public interface LichSuKyMapper extends EntityMapper<LichSuKyDTO, LichSuKy> {
    @Mapping(target = "tepVanBan", source = "tepVanBan", qualifiedByName = "tepVanBanTenTep")
    @Mapping(target = "nguoiDung", source = "nguoiDung", qualifiedByName = "nguoiDungHoTen")
    @Mapping(target = "chungThuSo", source = "chungThuSo", qualifiedByName = "chungThuSoSoSerial")
    LichSuKyDTO toDto(LichSuKy s);

    @Named("tepVanBanTenTep")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "tenTep", source = "tenTep")
    TepVanBanDTO toDtoTepVanBanTenTep(TepVanBan tepVanBan);

    @Named("nguoiDungHoTen")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "hoTen", source = "hoTen")
    NguoiDungDTO toDtoNguoiDungHoTen(NguoiDung nguoiDung);

    @Named("chungThuSoSoSerial")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "soSerial", source = "soSerial")
    ChungThuSoDTO toDtoChungThuSoSoSerial(ChungThuSo chungThuSo);
}
