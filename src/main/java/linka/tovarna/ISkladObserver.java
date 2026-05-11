package linka.tovarna;

import java.util.Map;

public interface ISkladObserver {
    void onSkladUpdate(Map<IObjektSkladu, Integer> obsahSkladu);
}
