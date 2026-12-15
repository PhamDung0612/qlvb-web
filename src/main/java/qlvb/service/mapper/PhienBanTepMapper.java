package qlvb.service.mapper;

import org.mapstruct.*;
import qlvb.domain.NguoiDung;
import qlvb.domain.PhienBanTep;
import qlvb.domain.TepVanBan;
import qlvb.service.dto.NguoiDungDTO;
import qlvb.service.dto.PhienBanTepDTO;
import qlvb.service.dto.TepVanBanDTO;

/**
 * Mapper for the entity {@link PhienBanTep} and its DTO {@link PhienBanTepDTO}.
 */
@Mapper(componentModel = "spring")
public interface PhienBanTepMapper extends EntityMapper<PhienBanTepDTO, PhienBanTep> {
    @Mapping(target = "tepVanBan", source = "tepVanBan", qualifiedByName = "tepVanBanTenTep")
    @Mapping(target = "nguoiTao", source = "nguoiTao", qualifiedByName = "nguoiDungHoTen")
    PhienBanTepDTO toDto(PhienBanTep s);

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
