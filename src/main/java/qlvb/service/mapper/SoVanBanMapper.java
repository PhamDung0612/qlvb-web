package qlvb.service.mapper;

import org.mapstruct.*;
import qlvb.domain.DonVi;
import qlvb.domain.SoVanBan;
import qlvb.service.dto.DonViDTO;
import qlvb.service.dto.SoVanBanDTO;

/**
 * Mapper for the entity {@link SoVanBan} and its DTO {@link SoVanBanDTO}.
 */
@Mapper(componentModel = "spring")
public interface SoVanBanMapper extends EntityMapper<SoVanBanDTO, SoVanBan> {
    @Mapping(target = "donVi", source = "donVi", qualifiedByName = "donViTen")
    SoVanBanDTO toDto(SoVanBan s);

    @Named("donViTen")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "ten", source = "ten")
    DonViDTO toDtoDonViTen(DonVi donVi);
}
