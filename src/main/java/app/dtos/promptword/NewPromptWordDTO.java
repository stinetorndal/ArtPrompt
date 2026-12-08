package app.dtos.promptword;

import app.entities.PromptCategory;

//Det admin sender, når et nyt ord skal oprettes: én kategori og ét ord
public record NewPromptWordDTO (PromptCategory promptCategory, String word){
}
//Record er en klasse, der kun indeholder data. Java laver så selv konstruktør og gettere