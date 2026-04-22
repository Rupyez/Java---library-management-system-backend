package np.rduwal.genre.mapper;

import np.rduwal.genre.entity.GenreEntity;
import np.rduwal.genre.io.GenreRequest;
import np.rduwal.genre.io.GenreResponse;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface GenreMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parentGenre", ignore = true)
    @Mapping(target = "subGenres", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    GenreEntity toEntity(GenreRequest request);

    @Mapping(target = "parentGenreId", source = "parentGenre.id")
    @Mapping(target = "parentGenreName", source = "parentGenre.name")
    @Mapping(target = "subGenres", source = "subGenres")
    GenreResponse toResponse(GenreEntity entity);

    List<GenreResponse> toResponseList(List<GenreEntity> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parentGenre", ignore = true)
    @Mapping(target = "subGenres", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(GenreRequest request, @MappingTarget GenreEntity entity);
}