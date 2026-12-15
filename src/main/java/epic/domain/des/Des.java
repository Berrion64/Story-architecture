package epic.domain.des;

import java.util.List;

public interface Des {
    record ResultatDe(int total, List<Integer> jets, int bonus) {}

    ResultatDe roll(int nb, int faces, int bonus);
}
