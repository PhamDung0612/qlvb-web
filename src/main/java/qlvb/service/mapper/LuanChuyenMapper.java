package qlvb.service.mapper;

import org.mapstruct.*;
import qlvb.domain.LuanChuyen;
import qlvb.domain.NguoiDung;
import qlvb.domain.VanBan;
import qlvb.service.dto.LuanChuyenDTO;
import qlvb.service.dto.NguoiDungDTO;
import qlvb.service.dto.VanBanDTO;

/**
 * Mapper for the entity {@link LuanChuyen} and its DTO {@link LuanChuyenDTO}.
 */
@Mapper(componentModel = "spring")
public interface LuanChuyenMapper extends EntityMapper<LuanChuyenDTO, LuanChuyen> {
    @Mapping(target = "vanBan", source = "vanBan", qualifiedByName = "vanBanTrichYeu")
    @Mapping(target = "nguoiGui", source = "nguoiGui", qualifiedByName = "nguoiDungHoTen")
    @Mapping(target = "nguoiNhan", source = "nguoiNhan", qualifiedByName = "nguoiDungHoTen")
    LuanChuyenDTO toDto(LuanChuyen s);

    @Named("vanBanTrichYeu")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "trichYeu", source = "trichYeu")
    VanBanDTO toDtoVanBanTrichYeu(VanBan vanBan);

    @Named("nguoiDungHoTen")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "hoTen", source = "hoTen")
    NguoiDungDTO toDtoNguoiDungHoTen(NguoiDung nguoiDung);
}
