package ma.m2i.mini_project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SalleDTO {
    private Long id;
    private Long numeroSalle;
    private List<MaterielDTO> materiels; // Changez ici pour accepter MaterielDTO
    private DescriptionsSalleDTO descriptionsSalle; // Si utilisé
}
