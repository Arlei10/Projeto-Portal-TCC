package com.ifba.Gerenciador_TCC.usuario.mapper;

import com.ifba.Gerenciador_TCC.usuario.domain.dto.UsuarioDTO;
import com.ifba.Gerenciador_TCC.usuario.domain.entity.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public abstract class UsuarioMapper {
    @Mapping(target = "identitySubject", ignore = true)
    public abstract Usuario dtoToUsuario(UsuarioDTO usuarioDTO);
    public abstract UsuarioDTO usuarioToDTO(Usuario usuario);
}
