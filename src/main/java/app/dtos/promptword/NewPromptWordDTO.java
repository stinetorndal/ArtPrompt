package app.dtos.promptword;

import app.entities.PromptCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
//Det admin sender, når et nyt ord skal oprettes: én kategori og ét ord
public class NewPromptWordDTO {
    private PromptCategory category;
    private String word;
}