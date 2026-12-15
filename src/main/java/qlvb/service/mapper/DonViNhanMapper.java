package qlvb.service.mapper;

import org.mapstruct.*;
import qlvb.domain.DonVi;
import qlvb.domain.DonViNhan;
import qlvb.domain.VanBan;
import qlvb.service.dto.DonViDTO;
import qlvb.service.dto.DonViNhanDTO;
import qlvb.service.dto.VanBanDTO;

/**
 * Mapper for the entity {@link DonViNhan} and its DTO {@link DonViNhanDTO}.
 */
@Mapper(componentModel = "spring")
public interface DonViNhanMapper extends EntityMapper<DonViNhanDTO, DonViNhan> {
    @Mapping(target = "vanBanDi", source = "vanBanDi", qualifiedByName = "vanBanTrichYeu")
    @Mapping(target = "donVi", source = "donVi", qualifiedByName = "donViTen")
    @Mapping(target = "vanBanDen", source = "vanBanDen", qualifiedByName = "vanBanTrichYeu")
    DonViNhanDTO toDto(DonViNhan s);

    @Named("vanBanTrichYeu")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "trichYeu", source = "trichYeu")
    VanBanDTO toDtoVanBanTrichYeu(VanBan vanBan);

    @Named("donViTen")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "ten", source = "ten")
    DonViDTO toDtoDonViTen(DonVi donVi);
}
