package contracts;

import java.util.List;
import model.AllowanceData;

public interface AllowanceRepository {
    void save(AllowanceData allowance);

    List<AllowanceData> findAll();
}
