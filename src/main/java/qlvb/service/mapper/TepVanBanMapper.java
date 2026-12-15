package qlvb.service.mapper;

import org.mapstruct.*;
import qlvb.domain.TepVanBan;
import qlvb.domain.VanBan;
import qlvb.service.dto.TepVanBanDTO;
import qlvb.service.dto.VanBanDTO;

/**
 * Mapper for the entity {@link TepVanBan} and its DTO {@link TepVanBanDTO}.
 */
@Mapper(componentModel = "spring")
public interface TepVanBanMapper extends EntityMapper<TepVanBanDTO, TepVanBan> {
    @Mapping(target = "vanBan", source = "vanBan", qualifiedByName = "vanBanTrichYeu")
    TepVanBanDTO toDto(TepVanBan s);

    @Named("vanBanTrichYeu")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "trichYeu", source = "trichYeu")
    VanBanDTO toDtoVanBanTrichYeu(VanBan vanBan);
}
