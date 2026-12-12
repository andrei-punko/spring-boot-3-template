package by.andd3dfx.templateapp.validation;

import by.andd3dfx.templateapp.dto.ArticleUpdateDto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Counts non-null patch fields explicitly. Reflection would also see static/synthetic fields
 * added by instrumentation (for example, JaCoCo's {@code $jacocoData}), which breaks the count.
 */
public class OnlyOneFieldModifiedValidator implements ConstraintValidator<OnlyOneFieldModified, ArticleUpdateDto> {

    @Override
    public boolean isValid(ArticleUpdateDto articleUpdateDto, ConstraintValidatorContext context) {
        if (articleUpdateDto == null) {
            return true;
        }

        int count = 0;
        if (articleUpdateDto.getTitle() != null) {
            count++;
        }
        if (articleUpdateDto.getSummary() != null) {
            count++;
        }
        if (articleUpdateDto.getText() != null) {
            count++;
        }
        return count == 1;
    }
}
