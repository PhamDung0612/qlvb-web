package qlvb.service.mapper;

import org.mapstruct.*;
import qlvb.domain.DonVi;
import qlvb.service.dto.DonViDTO;

/**
 * Mapper for the entity {@link DonVi} and its DTO {@link DonViDTO}.
 */
@Mapper(componentModel = "spring")
public interface DonViMapper extends EntityMapper<DonViDTO, DonVi> {
    @Mapping(target = "parent", source = "parent", qualifiedByName = "donViTen")
    DonViDTO toDto(DonVi s);

    @Named("donViTen")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "ten", source = "ten")
    DonViDTO toDtoDonViTen(DonVi donVi);
}
