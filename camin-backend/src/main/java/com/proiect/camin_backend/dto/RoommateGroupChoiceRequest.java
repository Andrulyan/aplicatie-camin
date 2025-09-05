package com.proiect.camin_backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoommateGroupChoiceRequest {
    @NotNull(message = "Lista de colegi este obligatorie")
    @Size(min = 3, max = 3, message = "Trebuie să selectezi exact 3 colegi pentru o echipă de 4")
    private List<Long> peerIds;
}
