package qlvb.service.mapper;

import org.mapstruct.*;
import qlvb.domain.NguoiDung;
import qlvb.domain.NguoiKy;
import qlvb.domain.TepVanBan;
import qlvb.service.dto.NguoiDungDTO;
import qlvb.service.dto.NguoiKyDTO;
import qlvb.service.dto.TepVanBanDTO;

/**
 * Mapper for the entity {@link NguoiKy} and its DTO {@link NguoiKyDTO}.
 */
@Mapper(componentModel = "spring")
public interface NguoiKyMapper extends EntityMapper<NguoiKyDTO, NguoiKy> {
    @Mapping(target = "tepVanBan", source = "tepVanBan", qualifiedByName = "tepVanBanTenTep")
    @Mapping(target = "nguoiDung", source = "nguoiDung", qualifiedByName = "nguoiDungHoTen")
    NguoiKyDTO toDto(NguoiKy s);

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
}
