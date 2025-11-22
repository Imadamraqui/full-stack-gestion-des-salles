package ma.m2i.mini_project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DescriptionsSalleDTO {
    private String typeSalle;
    private int capacite;
    private boolean disponibilite;
}
