package cesar.nataniel.activitiesmanagementbackend.mapper;

import cesar.nataniel.activitiesmanagementbackend.dto.RequestResponseDTO;
import cesar.nataniel.activitiesmanagementbackend.model.Response;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ResponseMapper {
    private final ModelMapper modelMapper;

    @Autowired
    public ResponseMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;

        this.modelMapper.typeMap(RequestResponseDTO.class, Response.class)
                .addMappings(mapper -> mapper.skip(Response::setId));
    }

    public RequestResponseDTO toDTO(Response response) {
        return modelMapper.map(response, RequestResponseDTO.class);
    }

    public Response toEntity(RequestResponseDTO responseDTO) {
        return modelMapper.map(responseDTO, Response.class);
    }
}