package tn.esprit.backend.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EquipeDTO {

    private Long id;
    private String nom;
    private String specialite;
    private Long entrepriseId;

    @Builder.Default
    private List<Long> projetIds = new ArrayList<>();
}
