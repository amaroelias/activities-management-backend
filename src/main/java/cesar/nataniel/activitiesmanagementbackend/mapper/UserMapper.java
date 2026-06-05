package cesar.nataniel.activitiesmanagementbackend.mapper;

import cesar.nataniel.activitiesmanagementbackend.dto.RequestUserDTO;
import cesar.nataniel.activitiesmanagementbackend.model.User;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    private final ModelMapper modelMapper;

    @Autowired
    public UserMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.modelMapper.typeMap(RequestUserDTO.class, User.class)
                .addMappings(mapper -> mapper.skip(User::setId));
    }

    public RequestUserDTO toDTO(User user) {
        return modelMapper.map(user, RequestUserDTO.class);
    }

    public User toEntity(RequestUserDTO dto) {
        return modelMapper.map(dto, User.class);
    }
}
