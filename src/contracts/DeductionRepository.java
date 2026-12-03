package contracts;

import model.DeductionData;

public interface DeductionRepository {
    void save(DeductionData deduction);
}
