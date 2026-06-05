package esanto.lucas.continumn.dto;

import esanto.lucas.continumn.model.Categoria;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public record SerieDTO(
 Long id,
 String titulo,
 Integer totalTemp,
 Double avaliacao,
 Categoria genero,
 String atores,
 String sinopse,
 String poster)
{

}
