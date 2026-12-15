package qlvb.service.mapper;

import org.mapstruct.*;
import qlvb.domain.DonVi;
import qlvb.domain.NguoiDung;
import qlvb.domain.SoVanBan;
import qlvb.domain.VanBan;
import qlvb.service.dto.DonViDTO;
import qlvb.service.dto.NguoiDungDTO;
import qlvb.service.dto.SoVanBanDTO;
import qlvb.service.dto.VanBanDTO;

/**
 * Mapper for the entity {@link VanBan} and its DTO {@link VanBanDTO}.
 */
@Mapper(componentModel = "spring")
public interface VanBanMapper extends EntityMapper<VanBanDTO, VanBan> {
    @Mapping(target = "donVi", source = "donVi", qualifiedByName = "donViTen")
    @Mapping(target = "soVanBan", source = "soVanBan", qualifiedByName = "soVanBanTen")
    @Mapping(target = "nguoiTao", source = "nguoiTao", qualifiedByName = "nguoiDungHoTen")
    @Mapping(target = "nguoiXuLy", source = "nguoiXuLy", qualifiedByName = "nguoiDungHoTen")
    VanBanDTO toDto(VanBan s);

    @Named("donViTen")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "ten", source = "ten")
    DonViDTO toDtoDonViTen(DonVi donVi);

    @Named("soVanBanTen")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "ten", source = "ten")
    SoVanBanDTO toDtoSoVanBanTen(SoVanBan soVanBan);

    @Named("nguoiDungHoTen")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "hoTen", source = "hoTen")
    NguoiDungDTO toDtoNguoiDungHoTen(NguoiDung nguoiDung);
}
