package qlvb.service.mapper;

import org.mapstruct.*;
import qlvb.domain.ChungThuSo;
import qlvb.domain.NguoiDung;
import qlvb.service.dto.ChungThuSoDTO;
import qlvb.service.dto.NguoiDungDTO;

/**
 * Mapper for the entity {@link ChungThuSo} and its DTO {@link ChungThuSoDTO}.
 */
@Mapper(componentModel = "spring")
public interface ChungThuSoMapper extends EntityMapper<ChungThuSoDTO, ChungThuSo> {
    @Mapping(target = "nguoiDung", source = "nguoiDung", qualifiedByName = "nguoiDungHoTen")
    ChungThuSoDTO toDto(ChungThuSo s);

    @Named("nguoiDungHoTen")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "hoTen", source = "hoTen")
    NguoiDungDTO toDtoNguoiDungHoTen(NguoiDung nguoiDung);
}
