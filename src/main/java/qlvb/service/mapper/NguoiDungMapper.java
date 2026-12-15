package qlvb.service.mapper;

import org.mapstruct.*;
import qlvb.domain.ChucVu;
import qlvb.domain.DonVi;
import qlvb.domain.NguoiDung;
import qlvb.domain.User;
import qlvb.service.dto.ChucVuDTO;
import qlvb.service.dto.DonViDTO;
import qlvb.service.dto.NguoiDungDTO;
import qlvb.service.dto.UserDTO;

/**
 * Mapper for the entity {@link NguoiDung} and its DTO {@link NguoiDungDTO}.
 */
@Mapper(componentModel = "spring")
public interface NguoiDungMapper extends EntityMapper<NguoiDungDTO, NguoiDung> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "donVi", source = "donVi", qualifiedByName = "donViTen")
    @Mapping(target = "chucVu", source = "chucVu", qualifiedByName = "chucVuTen")
    NguoiDungDTO toDto(NguoiDung s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("donViTen")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "ten", source = "ten")
    DonViDTO toDtoDonViTen(DonVi donVi);

    @Named("chucVuTen")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "ten", source = "ten")
    ChucVuDTO toDtoChucVuTen(ChucVu chucVu);
}
