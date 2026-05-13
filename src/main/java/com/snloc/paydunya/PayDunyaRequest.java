package com.snloc.paydunya;

import java.util.List;
import java.util.Map;

public class PayDunyaRequest {
    public String invoice;
    public Map<String, String> store;
    public List<Map<String, Object>> items;
    public Map<String, Object> actions;
}
