package qlvb.service.mapper;

import org.mapstruct.*;
import qlvb.domain.ChucVu;
import qlvb.service.dto.ChucVuDTO;

/**
 * Mapper for the entity {@link ChucVu} and its DTO {@link ChucVuDTO}.
 */
@Mapper(componentModel = "spring")
public interface ChucVuMapper extends EntityMapper<ChucVuDTO, ChucVu> {}
